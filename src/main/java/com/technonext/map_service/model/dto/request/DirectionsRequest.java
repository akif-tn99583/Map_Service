package com.technonext.map_service.model.dto.request;

import com.technonext.map_service.model.dto.response.LatLng;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Valid
public class DirectionsRequest {

    @NotNull(message = "Origin location is required")
    @Valid
    private LatLng origin;

    @NotNull(message = "Destination location is required")
    @Valid
    private LatLng destination;

    @Pattern(
            regexp = "(?i)^(DRIVE|CAR|WALK|WALKING|BICYCLE|TWO_WHEELER)$",
            message = "Travel mode must be one of: DRIVE, WALK, WALKING, BICYCLE, TWO_WHEELER"
    )
    @Builder.Default
    private String mode = "DRIVE";

    @Valid
    private List<WaypointWithOrder> waypoints;
}