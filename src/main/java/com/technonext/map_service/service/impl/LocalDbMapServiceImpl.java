package com.technonext.map_service.service.impl;

import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.dto.request.PlaceSearchRequest;
import com.technonext.map_service.model.dto.request.ReverseGeocodeRequest;
import com.technonext.map_service.model.dto.request.SuggestedLocationsRequest;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.entity.GeoCoding;
import com.technonext.map_service.model.entity.MapLocations;
import com.technonext.map_service.model.enums.PlaceCategory;
import com.technonext.map_service.redis.service.RedisService;
import com.technonext.map_service.repository.GeoCodingRepository;
import com.technonext.map_service.repository.MapLocationsRepository;
import com.technonext.map_service.service.H3Service;
import com.technonext.map_service.service.LocalMapService;
import com.technonext.map_service.util.DateTimeUtils;
import com.technonext.map_service.util.GeoUtils;
import io.netty.util.internal.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneId;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LocalDbMapServiceImpl implements LocalMapService {

    private final GeoCodingRepository geoCodingRepository;
    private final RedisService redisService;
    private final H3Service h3Service;
    private final MapLocationsRepository mapLocationsRepository;

    @Override
    public CompletableFuture<List<LocationMarker>> geocode(PlaceSearchRequest request) {
        return CompletableFuture.supplyAsync(() -> {
            List<LocationMarker> results = geoCodingRepository.findAllByNameStartingWithIgnoringCase(request.getQuery(), Limit.of(request.getLimit()))
                    .stream()
                    .map(LocationMarker::new)
                    .toList();

            if (results.isEmpty()) {
                throw new ServiceException("No data found in local DB", null);
            }

            return results;
        });
    }

    @Override
    public CompletableFuture<LocationMarker> reverseGeocode(ReverseGeocodeRequest request) {
        return CompletableFuture.supplyAsync(() -> {
            String normalizedLatLon = createNormalizedLatLon(request.getLat(), request.getLon());
            GeoCoding geo = geoCodingRepository.findByNormalizedLatLon(normalizedLatLon);

            if (geo == null) {
                throw new ServiceException("No data found in local DB", null);
            }

            return new LocationMarker(geo);
        });
    }

    @Override
    public CompletableFuture<List<GeoCoding>> saveLocationData(List<LocationMarker> locationMarkers) {
        return CompletableFuture.supplyAsync(() -> {
            if (locationMarkers == null || locationMarkers.isEmpty()) {
                return List.of();
            }

            List<String> normalizedKeys = locationMarkers.stream()
                    .peek(this::normalizeMarkerCoordinates)
                    .map(marker -> createNormalizedLatLon(marker.getLat(), marker.getLng()))
                    .toList();

            List<GeoCoding> existing = geoCodingRepository.findAllByNormalizedLatLonIn(normalizedKeys);
            Set<String> existingKeys = existing.stream()
                    .map(GeoCoding::getNormalizedLatLon)
                    .collect(Collectors.toSet());

            List<GeoCoding> toSave = locationMarkers.stream()
                    .map(this::convertToGeoCoding)
                    .filter(geo -> !existingKeys.contains(geo.getNormalizedLatLon()))
                    .toList();

            return geoCodingRepository.saveAll(toSave);
        });
    }

    @Override
    public List<LocationMarker> getSuggestedLocations(SuggestedLocationsRequest request) {
        return geoCodingRepository.findAll(PageRequest.of(0, request.getLimit()))
                .stream()
                .map(LocationMarker::new)
                .toList();
    }

    // Utility methods

    /**
     * Normalizes coordinates to 6 decimal places for consistency
     */
    private void normalizeMarkerCoordinates(LocationMarker marker) {
        marker.setLat(roundToSixDecimals(marker.getLat()));
        marker.setLng(roundToSixDecimals(marker.getLng()));
    }

    /**
     * Rounds a double value to 6 decimal places
     */
    private double roundToSixDecimals(double value) {
        return Math.round(value * 1_000_000.0) / 1_000_000.0;
    }

    /**
     * Creates a normalized lat_lon string for database lookup
     */
    private String createNormalizedLatLon(double lat, double lon) {
        return roundToSixDecimals(lat) + "_" + roundToSixDecimals(lon);
    }

    /**
     * Converts LocationMarker to GeoCoding entity without saving
     */
    private GeoCoding convertToGeoCoding(LocationMarker locationMarker) {
        GeoCoding geoCoding = new GeoCoding();

        geoCoding.setPlaceId(locationMarker.getPlaceId());
        geoCoding.setName(locationMarker.getAddress());
        geoCoding.setLatitude(roundToSixDecimals(locationMarker.getLat()));
        geoCoding.setLongitude(roundToSixDecimals(locationMarker.getLng()));
        geoCoding.setNormalizedLatLon(createNormalizedLatLon(geoCoding.getLatitude(), geoCoding.getLongitude()));
        geoCoding.setH3CellIndex(h3Service.getCellIndexFromLatLon(locationMarker.getLat(), locationMarker.getLng()));
        geoCoding.setSearchScore(0);

        // Handle category conversion safely
        if (locationMarker.getCategory() != null) {
            geoCoding.setCategory(locationMarker.getCategory().stream()
                    .map(PlaceCategory::name)
                    .toList());
        }

        // Handle source conversion safely
        if (locationMarker.getSource() != null) {
            geoCoding.setSource(locationMarker.getSource().name());
        }

        return geoCoding;
    }

    @Override
    public CompletableFuture<Void> writeToLocalDbAsync(List<LocationMarker> locationMarkers) {

        return CompletableFuture.runAsync(() -> {
            try {
                List<MapLocations> mapLocations = locationMarkers.stream()
                        .map(this::convertToMapLocation)
                        .collect(Collectors.toList());

                mapLocations.stream()
                        .forEach(location -> mapLocationsRepository.save(location));

                log.info("Location data saved to ScyllaDB successfully");
            } catch (Exception e) {
                log.error("Error saving location data to ScyllaDB", e);
            }
        });

    }

    private MapLocations convertToMapLocation(LocationMarker marker) {

        Instant creationTime = Instant.now();

        return MapLocations.builder()
                .longitude(GeoUtils.convertToSixDecimalPlaces(marker.getLng()))
                .latitude(GeoUtils.convertToSixDecimalPlaces(marker.getLat()))
                .address(marker.getAddress())
                .placeId(StringUtil.EMPTY_STRING)
                .givenPlaceId(Objects.nonNull(marker.getPlaceId()) ? marker.getPlaceId() : "")
                .source(marker.getSource().toString())
                .categories(convertCategories(marker))
                .normalizedLatLong(GeoUtils.generateNormalizedLatLong(marker))
                .createdAt(creationTime)
                .updatedAt(creationTime)
                .h3CellIndex(h3Service.getCellIndexFromLatLon(marker.getLat(), marker.getLng()))
                .weekOfYear(DateTimeUtils.getWeekOfYear(creationTime))
                .build();
    }

    private static List<String> convertCategories(LocationMarker marker) {
        return marker.getCategory().stream()
                .map(PlaceCategory::name)
                .collect(Collectors.toList());
    }

}