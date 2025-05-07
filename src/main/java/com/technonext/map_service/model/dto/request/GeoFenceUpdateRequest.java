package com.technonext.map_service.model.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GeoFenceUpdateRequest {
    private String geoJson; // GeoJSON format for geo-fence boundaries or restrictions
}
