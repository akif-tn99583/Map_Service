package com.technonext.map_service.model.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RouteOptimizationRequest {
    private String[] waypoints; // Waypoints for the route optimization
}
