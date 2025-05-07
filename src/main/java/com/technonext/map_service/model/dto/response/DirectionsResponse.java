package com.technonext.map_service.model.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DirectionsResponse {
    private String routeDetails; // Detailed information about the route
    private String estimatedTime; // Estimated time for the journey
    private String distance; // Distance for the journey
}
