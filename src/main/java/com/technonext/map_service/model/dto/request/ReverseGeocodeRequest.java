package com.technonext.map_service.model.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReverseGeocodeRequest {
    private double lat; // Latitude
    private double lon; // Longitude
    private String language;
}
