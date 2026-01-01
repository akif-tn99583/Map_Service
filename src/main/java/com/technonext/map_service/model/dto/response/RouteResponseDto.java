package com.technonext.map_service.model.dto.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RouteResponseDto {
    private LatLng startLocation;
    private LatLng endLocation;
    private String source;
    private List<RouteDto> routes;
}