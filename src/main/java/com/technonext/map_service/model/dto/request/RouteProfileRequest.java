package com.technonext.map_service.model.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RouteProfileRequest {
    private String pickup; // Pickup location
    private String destination; // Destination location
}
