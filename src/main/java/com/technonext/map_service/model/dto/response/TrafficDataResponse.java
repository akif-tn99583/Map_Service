package com.technonext.map_service.model.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TrafficDataResponse {
    private String trafficStatus; // Status of traffic (e.g., clear, congested)
    private String delayTime; // Estimated delay due to traffic
}
