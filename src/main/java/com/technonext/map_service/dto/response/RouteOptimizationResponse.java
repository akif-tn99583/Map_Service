package com.technonext.map_service.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RouteOptimizationResponse {
    private String optimizedRoute; // The best optimized route considering conditions
    private String estimatedTime; // Estimated time for the optimized route
}
