package com.technonext.map_service.model.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DirectionsRequest {
    private String from; // Starting point
    private String to;   // Destination point
}
