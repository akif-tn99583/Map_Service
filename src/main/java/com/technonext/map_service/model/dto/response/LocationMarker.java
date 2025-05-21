package com.technonext.map_service.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocationMarker {
    private double lat;
    private double lng;
    private String address;
    private String category;
    private String source;
}