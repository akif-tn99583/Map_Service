package com.technonext.map_service.model.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GeoFenceResponse {
    private String geoJson; // GeoJSON representation of the geo-fence
    private boolean isActive; // Whether the geo-fence is active or not
}
