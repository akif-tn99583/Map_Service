package com.technonext.map_service.model.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GeoFenceRequest {
    private String regionId; // ID of the region for the geo-fence
}
