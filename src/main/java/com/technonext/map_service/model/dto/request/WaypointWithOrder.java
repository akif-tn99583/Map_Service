package com.technonext.map_service.model.dto.request;

import com.technonext.map_service.model.dto.response.LatLng;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Valid
public class WaypointWithOrder {

    @NotNull(message = "Waypoint location is required")
    @Valid
    private LatLng location;

    @NotNull(message = "Order is required")
    @Min(value = 0, message = "Order must be non-negative")
    private Integer order;
}