package com.technonext.map_service.service.impl;

import com.technonext.map_service.model.dto.response.LatLng;
import com.technonext.map_service.model.dto.response.RouteResponseV2;
import com.technonext.map_service.model.entity.Route;
import com.technonext.map_service.model.entity.RouteSegment;
import com.technonext.map_service.model.enums.TravelMode;
import com.technonext.map_service.repository.cassandra.RouteRepository;
import com.technonext.map_service.repository.cassandra.RouteSegmentRepository;
import com.technonext.map_service.service.H3Service;
import com.technonext.map_service.service.RouteDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RouteDataServiceImpl implements RouteDataService {
    private final RouteRepository routeRepository;
    private final RouteSegmentRepository routeSegmentRepository;
    private final H3Service h3Service;

    @Override
    public void saveRouteData(RouteResponseV2 routeResponse) {
        if (routeResponse == null) return;
        List<Route> routesToSave = new ArrayList<>();
        List<RouteSegment> routeSegmentsToSave = new ArrayList<>();
        Instant journeyTime = Instant.now();
        routeResponse.getRoutes().forEach(route -> {
            String routeId = getRouteId(route.getStartLocation(), route.getEndLocation(), routeResponse.getTravelMode());
            String polyLine = StringUtils.isBlank(route.getPolyline()) ? routeResponse.getPolyline() : route.getPolyline();
            routesToSave.add(Route.builder()
                    .routeId(routeId)
                    .sourceLat(route.getStartLocation().getLatitude())
                    .sourceLon(route.getStartLocation().getLongitude())
                    .destinationLat(route.getEndLocation().getLatitude())
                    .destinationLon(route.getEndLocation().getLongitude())
                    .travelMode(routeResponse.getTravelMode())
                    .sourceH3IndexRes9(
                            h3Service.getCellIndexFromLatLon(
                                    route.getStartLocation().getLatitude(), route.getStartLocation().getLongitude(), 9
                            )
                    )
                    .destinationH3IndexRes9(
                            h3Service.getCellIndexFromLatLon(
                                    route.getEndLocation().getLatitude(), route.getEndLocation().getLongitude(), 9
                            )
                    )
                    .journeyDate(journeyTime)
                    .distanceInMeters(route.getDistance().intValue())
                    .durationInSeconds(route.getDuration().intValue())
                    .idealDurationInSeconds(route.getIdealDuration().intValue())
                    .polyline(polyLine)
                    .build());

            route.getSegments().forEach(segment -> routeSegmentsToSave.add(
                    RouteSegment.builder()
                            .routeId(routeId)
                            .segmentOrder(segment.getWaypointOrder())
                            .sourceLat(segment.getStartLocation().getLatitude())
                            .sourceLon(segment.getStartLocation().getLongitude())
                            .destinationLat(segment.getEndLocation().getLatitude())
                            .destinationLon(segment.getEndLocation().getLongitude())
                            .distanceInMeters(segment.getDistance().intValue())
                            .durationInSeconds(segment.getDuration().intValue())
                            .journeyDate(journeyTime)
                            .polyline(segment.getPolyline())
                            .build()
            ));
        });

        routeRepository.saveAll(routesToSave);
        routeSegmentRepository.saveAll(routeSegmentsToSave);
    }

    private String getRouteId(LatLng sourceLatLng, LatLng destLatLng, TravelMode travelMode) {
        String sourceH3 = h3Service.getCellIndexFromLatLon(sourceLatLng.getLatitude(), sourceLatLng.getLongitude());
        String destinationH3 = h3Service.getCellIndexFromLatLon(destLatLng.getLatitude(), destLatLng.getLongitude());
        String key = String.format("%s|%s|%s",
                sourceH3, destinationH3, travelMode.getTnMapsValue());
        try {

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(key.getBytes(StandardCharsets.UTF_8));

            // Convert to hex and take first 16 characters
            return HexFormat.of().formatHex(hashBytes).substring(0, 16);
        } catch (NoSuchAlgorithmException e) {
            log.error("could not generate routeId");
            return key;
        }
    }
}
