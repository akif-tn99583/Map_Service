package com.technonext.map_service.service.impl;

import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.dto.request.PlaceSearchRequest;
import com.technonext.map_service.model.dto.request.ReverseGeocodeRequest;
import com.technonext.map_service.model.dto.request.SuggestedLocationsRequest;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.entity.GeoCoding;
import com.technonext.map_service.model.entity.MapLocations;
import com.technonext.map_service.model.entity.Place;
import com.technonext.map_service.model.enums.PlaceCategory;
import com.technonext.map_service.model.params.PlaceSearchParams;
import com.technonext.map_service.repository.GeoCodingRepository;
import com.technonext.map_service.repository.MapLocationsRepository;
import com.technonext.map_service.repository.elastic.PlaceRepository;
import com.technonext.map_service.service.H3Service;
import com.technonext.map_service.service.LocalMapService;
import com.technonext.map_service.util.DateTimeUtils;
import com.technonext.map_service.util.GeoUtils;
import io.netty.util.internal.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LocalDbMapServiceImpl implements LocalMapService {

    private final GeoCodingRepository geoCodingRepository;
    private final H3Service h3Service;
    private final MapLocationsRepository mapLocationsRepository;
    private final PlaceRepository placeRepository;

    @Override
    public CompletableFuture<List<LocationMarker>> geocode(PlaceSearchRequest request) {
        return CompletableFuture.supplyAsync(() -> {
            List<LocationMarker> results = placeRepository.searchPlaces(PlaceSearchParams.builder().build())
                    .stream()
                    .map(this::getLocationMarker)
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
            String normalizedLatLon = request.getLat() + "_" + request.getLon();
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
            List<String> normalizedKeys = locationMarkers.stream()
                    .peek(marker -> {
                        marker.setLat(Double.parseDouble(String.format("%.6f", marker.getLat())));
                        marker.setLng(Double.parseDouble(String.format("%.6f", marker.getLng())));
                    })
                    .map(marker -> marker.getLat() + "_" + marker.getLng())
                    .toList();

            List<GeoCoding> existing = geoCodingRepository.findAllByNormalizedLatLonIn(normalizedKeys);
            Set<String> existingKeys = existing.stream()
                    .map(GeoCoding::getNormalizedLatLon)
                    .collect(Collectors.toSet());

            List<GeoCoding> toSave = locationMarkers.stream()
                    .map(this::geoCodingFromLocationMarker)
                    .filter(g -> !existingKeys.contains(g.getNormalizedLatLon()))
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

    private GeoCoding geoCodingFromLocationMarker(LocationMarker locationMarker) {
        GeoCoding geoCoding = new GeoCoding();

        geoCoding.setPlaceId(locationMarker.getPlaceId());
        geoCoding.setName(locationMarker.getAddress());
        geoCoding.setLatitude(Double.parseDouble(String.format("%.6f", locationMarker.getLat())));
        geoCoding.setLongitude(Double.parseDouble(String.format("%.6f", locationMarker.getLng())));
        geoCoding.setNormalizedLatLon(geoCoding.getLatitude() + "_" + geoCoding.getLongitude());
        geoCoding.setH3CellIndex(h3Service.getCellIndexFromLatLon(locationMarker.getLat(), locationMarker.getLng()));
        geoCoding.setCategory(locationMarker.getCategory().stream().map(PlaceCategory::name).toList());
        geoCoding.setSource(locationMarker.getSource().name());
        geoCoding.setSearchScore(0);

        geoCodingRepository.save(geoCoding);

        return geoCoding;
    }

    @Override
    public void writeToLocalDbAsync(List<LocationMarker> locationMarkers) {
        CompletableFuture.runAsync(() -> {
            try {
                List<MapLocations> mapLocations = locationMarkers.stream()
                        .map(this::convertToMapLocation)
                        .toList();

                mapLocationsRepository.saveAll(mapLocations);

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
                .givenPlaceId(StringUtils.defaultIfBlank(marker.getPlaceId(), StringUtils.EMPTY))
                .source(marker.getSource().toString())
                .categories(convertCategories(marker))
                .normalizedLatLong(GeoUtils.generateNormalizedLatLong(marker))
                .createdAt(creationTime)
                .updatedAt(creationTime)
                .h3CellIndex(h3Service.getCellIndexFromLatLon(marker.getLat(), marker.getLng()))
                .weekOfYear(DateTimeUtils.getWeekOfYear(creationTime))
                .build();
    }

    private List<String> convertCategories(LocationMarker marker) {
        return marker.getCategory().stream()
                .map(PlaceCategory::name)
                .collect(Collectors.toList());
    }

    private LocationMarker getLocationMarker(Place place) {
        return LocationMarker.builder()
                .placeId(place.getId())
                .lat(place.getLocation().getLat())
                .lng(place.getLocation().getLon())
                .category(place.getCategories())
                .source(place.getSource())
                .address(place.getAddress())
                .name(place.getName())
                .build();
    }
}