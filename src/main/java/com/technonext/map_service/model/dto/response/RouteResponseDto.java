package com.technonext.map_service.model.dto.response;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RouteResponseDto {
    private LatLng startLocation;
    private LatLng endLocation;
    private String source;
    private List<RouteDto> routes;
}