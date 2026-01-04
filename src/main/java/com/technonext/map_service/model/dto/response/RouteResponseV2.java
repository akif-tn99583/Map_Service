package com.technonext.map_service.model.dto.response;

import com.technonext.map_service.model.enums.TravelMode;
import lombok.*;

import java.util.List;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RouteResponseV2 {
    private LatLng startLocation;
    private LatLng endLocation;
    private TravelMode travelMode;

    private Double distance;        // Total distance in meters
    private Double duration;        // Total duration in seconds
    private String polyline;        // Encoded polyline for entire route
    private List<RouteDtoV2> routes; // Individual segments/steps

    public RouteResponseDto toRouteResponseDto(String source) {
        List<RouteDto> routes = this.routes.stream()
                .map(route -> (RouteDto) RouteDto.builder()
                        .polyline(route.getPolyline())
                        .distance(route.getDistance())
                        .duration(route.getDuration())
                        .segments(route.getSegments().stream()
                                .map(segment -> (Segment) Segment.builder()
                                        .startLocation(segment.getStartLocation())
                                        .endLocation(segment.getEndLocation())
                                        .polyline(segment.getPolyline())
                                        .distance(segment.getDistance())
                                        .duration(segment.getDuration())
                                        .waypointOrder(segment.getWaypointOrder())
                                        .build())
                                .toList())
                        .build())
                .toList();
        return RouteResponseDto.builder()
                .routes(routes)
                .source(source)
                .startLocation(startLocation)
                .endLocation(endLocation)
                .build();
    }
}
