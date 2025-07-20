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

        List<MapLocations> mapLocations = getMapLocationsList(locationMarkers);

        return saveLocationsAsync(mapLocations);
    }

    @NotNull
    private static List<MapLocations> getMapLocationsList(List<LocationMarker> locationMarkers) {
        return locationMarkers.stream()
                .map(marker -> MapLocations.builder()
                        .locationId(UUID.randomUUID())
                        .longitude(new BigDecimal(marker.getLng()).setScale(6, RoundingMode.HALF_UP))
                        .latitude(new BigDecimal(marker.getLat()).setScale(6, RoundingMode.HALF_UP))
                        .address(marker.getAddress())
                        .placeId(marker.getPlaceId())
                        .source(marker.getSource().toString())
                        .categories(marker.getCategory().stream()
                                .map(PlaceCategory::name)
                                .collect(Collectors.toList()))
                        .normalizedLatLong(
                                new BigDecimal(marker.getLat()).setScale(6, RoundingMode.HALF_UP).toPlainString() + "_" +
                                        new BigDecimal(marker.getLng()).setScale(6, RoundingMode.HALF_UP).toPlainString()
                        )
                        .createdAt(Instant.now())
                        .updatedAt(Instant.now())
                        .zoneId(convertToZoneId(marker.getLat(), marker.getLng()))
                        .build())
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

    private static String convertToZoneId(double lat, double lng) {
        try {
            H3Core h3 = H3Core.newInstance();

            long h3Index = h3.latLngToCell(lat, lng, H3_RESOLUTION);

            return Long.toHexString(h3Index);

        } catch (H3Exception e) {
            e.printStackTrace();
        } catch (IOException e) {
            log.error("Error converting to zone ID", e);
        }
        return null;
    }

}
