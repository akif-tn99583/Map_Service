package com.technonext.map_service.model.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PlaceSearchRequest {
    private String query; // User input for place search (e.g., address, landmark, etc.)
}
