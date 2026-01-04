package com.technonext.map_service.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RouteDtoV2 extends RouteDto {
    private LatLng startLocation;
    private LatLng endLocation;

    /**
     * This field is mapped to static duration of a route leg
     * the UOM is second.
     */
    private Double idealDuration;
}
