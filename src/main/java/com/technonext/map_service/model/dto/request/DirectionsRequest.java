package com.technonext.map_service.model.dto.request;

import com.technonext.map_service.model.dto.response.LatLng;
import com.technonext.map_service.model.enums.TravelMode;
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

    @Builder.Default
    private TravelMode mode = TravelMode.DRIVE;

    @Valid
    private List<WaypointWithOrder> waypoints;
}