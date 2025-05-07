package com.technonext.map_service.model.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TrafficDataRequest {
    private String routeId; // ID of the route for which traffic data is required
}
