package com.technonext.map_service.service;

import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.entity.MapLocations;
import com.technonext.map_service.model.enums.PlaceCategory;
import com.technonext.map_service.repository.MapLocationsRepository;
import com.uber.h3core.H3Core;
import com.uber.h3core.exceptions.H3Exception;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MapLocationAsyncService {

    private final MapLocationsRepository mapLocationsRepository;

    private static final int H3_RESOLUTION = 13;

    public CompletableFuture<Void> writeToLocalDbAsync(List<LocationMarker> locationMarkers) {

        return CompletableFuture.runAsync(() -> {
            try {
                List<MapLocations> mapLocations = locationMarkers.stream()
                        .map(MapLocationAsyncService::convertToMapLocation)
                        .collect(Collectors.toList());

                mapLocations.stream()
                        .forEach(location -> mapLocationsRepository.save(location));

                log.info("Location data saved to ScyllaDB successfully");
            } catch (Exception e) {
                log.error("Error saving location data to ScyllaDB", e);
            }
        });

    }

    @NotNull
    private static List<MapLocations> getMapLocationsList(List<LocationMarker> locationMarkers) {
        return locationMarkers.stream()
                .map(MapLocationAsyncService::convertToMapLocation)
                .collect(Collectors.toList());
    }


    public CompletableFuture<Void> saveLocationsAsync(List<MapLocations> mapLocations) {

        return CompletableFuture.runAsync(() -> {
            try {
                for (MapLocations location : mapLocations) {
                    mapLocationsRepository.save(location);
                }
                log.info("Location data saved to ScyllaDB successfully");
            } catch (Exception e) {
                log.error("Error saving location data to ScyllaDB", e);
            }
        });
    }

    private static MapLocations convertToMapLocation(LocationMarker marker) {
        return MapLocations.builder()
                .locationId(UUID.randomUUID())
                .longitude(roundToSixDecimalPlaces(marker.getLng()))
                .latitude(roundToSixDecimalPlaces(marker.getLat()))
                .address(marker.getAddress())
                .placeId(marker.getPlaceId())
                .source(marker.getSource().toString())
                .categories(convertCategories(marker))
                .normalizedLatLong(generateNormalizedLatLong(marker))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .zoneId(convertToZoneId(marker.getLat(), marker.getLng()))
                .build();
    }

    private static String convertToZoneId(double lat, double lng) {
        try {
            H3Core h3 = H3Core.newInstance();

            long h3Index = h3.latLngToCell(lat, lng, H3_RESOLUTION);

            return Long.toHexString(h3Index);

        } catch (H3Exception | IOException e) {
            log.error("Error converting to zone ID", e);
        }
        return null;
    }

    private static BigDecimal roundToSixDecimalPlaces(double value) {
        return new BigDecimal(value).setScale(6, RoundingMode.HALF_UP);
    }

    private static String generateNormalizedLatLong(LocationMarker marker) {
        return roundToSixDecimalPlaces(marker.getLat()).toPlainString() + "_" +
                roundToSixDecimalPlaces(marker.getLng()).toPlainString();
    }

    private static List<String> convertCategories(LocationMarker marker) {
        return marker.getCategory().stream()
                .map(PlaceCategory::name)
                .collect(Collectors.toList());
    }

}
