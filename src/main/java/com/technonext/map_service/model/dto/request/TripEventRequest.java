package com.technonext.map_service.model.dto.request;

import com.technonext.map_service.model.dto.response.LatLng;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripEventRequest {

    @NotNull(message = "Pickup location is required")
    private LatLng pickup;

    @NotNull(message = "Dropoff location is required")
    private LatLng dropoff;

}
