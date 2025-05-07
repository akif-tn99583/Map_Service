package com.technonext.map_service.model.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RouteProfileResponse {
    private String routeDetails; // Detailed profile of the route from pickup to destination
    private String estimatedTime; // Estimated time for the route
    private String distance; // Distance for the route
    private String trafficStatus; // Traffic status for the route
}
