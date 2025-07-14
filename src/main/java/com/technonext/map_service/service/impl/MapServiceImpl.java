package com.technonext.map_service.service.impl;

import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.dto.request.DirectionsRequest;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteResponseDto;
import com.technonext.map_service.model.enums.PlaceCategory;
import com.technonext.map_service.model.enums.PlaceSource;
import com.technonext.map_service.service.GoogleMapService;
import com.technonext.map_service.service.LocalMapService;
import com.technonext.map_service.service.MapService;
import com.technonext.map_service.service.TNMapService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class MapServiceImpl implements MapService {

    private final GoogleMapService googleMapService;
    private final TNMapService tnMapService;
    private final LocalMapService localMapService;

    private static final int TIMEOUT_SECONDS = 30;

    @Override
    public LocationMarker getReverseGeocode(double lat, double lon, String language) {
        return executeWithTripleFallback(
                "Reverse geocode",
                () -> localMapService.reverseGeocode(lat, lon, language),
                () -> tnMapService.reverseGeocode(lat, lon, language),
                () -> googleMapService.reverseGeocode(lat, lon, language)
        );
    }

    @Override
    public List<LocationMarker> getGeocode(String query, String language, int limit) {
        return executeWithTripleFallback(
                "Geocode",
                () -> localMapService.geocode(query, language, limit),
                () -> tnMapService.geocode(query, language, limit),
                () -> googleMapService.geocode(query, language, limit)
        );
    }

    @Override
    public RouteResponseDto getDirections(DirectionsRequest request) {
        log.info("Getting directions using request object: origin=({}, {}), destination=({}, {}), mode={}, waypoints={}",
                request.getOrigin().getLatitude(), request.getOrigin().getLongitude(),
                request.getDestination().getLatitude(), request.getDestination().getLongitude(),
                request.getMode(), request.getWaypoints() != null ? request.getWaypoints().size() : 0);

        return executeWithTripleFallback(
                "Directions",
                () -> CompletableFuture.failedFuture(new ServiceException("Local DB does not support routing", null)),
                () -> tnMapService.getDirections(request),
                () -> googleMapService.getDirections(request)
        );
    }

    @Override
    public List<LocationMarker> getSuggestedLocations(String query, String language, int limit) {
        log.info("Generating {} dummy suggested locations for query: {}", limit, query);

        // Sample location names and addresses combined
        String[] locations = {
                "Lalbagh Fort, Lalbagh, Old Dhaka", "Ahsan Manzil, Kumartoli, Old Dhaka",
                "National Parliament House, Sher-e-Bangla Nagar", "Dhakeshwari Temple, Bakshi Bazar, Old Dhaka",
                "Sadarghat, Old Dhaka", "New Market, Azimpur", "Dhanmondi Lake, Dhanmondi",
                "Ramna Park, Shahbag", "Gulshan Lake Park, Gulshan", "Hatirjheel, Tejgaon",
                "Jamuna Future Park, Kuril", "Bashundhara City, Panthapath", "Star Mosque, Armanitola, Old Dhaka",
                "Curzon Hall, Dhaka University", "Baldha Garden, Wari", "Suhrawardy Udyan, Shahbag",
                "Banani Lake, Banani", "Uttara Lake, Uttara", "Central Shaheed Minar, Dhaka Medical College",
                "Liberation War Museum, Agargaon"
        };

        // Lat, Long coordinates
        double[][] coordinates = {
                {23.7197, 90.3861}, {23.7087, 90.4064}, {23.7624, 90.3782}, {23.7197, 90.3925},
                {23.7051, 90.4125}, {23.7335, 90.3833}, {23.7461, 90.3742}, {23.7387, 90.3957},
                {23.7925, 90.4078}, {23.7538, 90.4074}, {23.8103, 90.4286}, {23.7508, 90.3915},
                {23.7108, 90.4089}, {23.7285, 90.3936}, {23.7199, 90.4264}, {23.7387, 90.3957},
                {23.7936, 90.4067}, {23.8759, 90.3795}, {23.7285, 90.3936}, {23.7774, 90.3685}
        };

        Random random = new Random();
        List<Integer> indices = IntStream.range(0, locations.length)
                .boxed()
                .collect(Collectors.toList());
        Collections.shuffle(indices, random);

        return indices.stream()
                .limit(limit)
                .map(i -> {
                    LocationMarker marker = new LocationMarker();
                    marker.setName(locations[i]);
                    marker.setAddress(locations[i]);
                    marker.setLat(coordinates[i][0]);
                    marker.setLng(coordinates[i][1]);
                    marker.setCategory(List.of(PlaceCategory.POI));
                    marker.setSource(PlaceSource.SUGGESTED);
                    return marker;
                })
                .collect(Collectors.toList());
    }

    // New triple fallback method
    private <T> T executeWithTripleFallback(String operationName,
                                            Supplier<CompletableFuture<T>> localCall,
                                            Supplier<CompletableFuture<T>> tnMapCall,
                                            Supplier<CompletableFuture<T>> googleMapCall) {
        try {
            log.info("Starting operation: {}", operationName);

            CompletableFuture<T> future = localCall.get()
                    .handle((result, ex) -> {
                        if (ex == null) {
                            log.info("{} succeeded with local DB", operationName);
                            return CompletableFuture.completedFuture(result);
                        } else {
                            log.info("{} failed with local DB, trying TN Maps", operationName);
                            return tnMapCall.get()
                                    .handle((tnResult, tnEx) -> {
                                        if (tnEx == null) {
                                            log.info("{} succeeded with TN Maps", operationName);
                                            return CompletableFuture.completedFuture(tnResult);
                                        } else {
                                            log.warn("{} failed with TN Maps, falling back to Google", operationName);
                                            return googleMapCall.get();
                                        }
                                    })
                                    .thenCompose(googleFuture -> googleFuture);
                        }
                    })
                    .thenCompose(fallbackFuture -> fallbackFuture)
                    .orTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS);

            T result = future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            log.info("{} succeeded", operationName);
            return result;

        } catch (Exception e) {
            log.error("{} failed: {}", operationName, e.getMessage(), e);
            throw new ServiceException(operationName + " failed: " + e.getMessage(), null);
        }
    }

}
