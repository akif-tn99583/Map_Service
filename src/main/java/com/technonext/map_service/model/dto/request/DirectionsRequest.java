package com.technonext.map_service.model.dto.request;

import com.technonext.map_service.model.dto.response.LatLng;
import com.technonext.map_service.model.enums.TravelMode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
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

    @NotNull(message = "From latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    private Double fromLat;

    @NotNull(message = "From longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    private Double fromLon;

    @NotNull(message = "To latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    private Double toLat;

    @NotNull(message = "To longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    private Double toLon;

    @Builder.Default
    private TravelMode mode = TravelMode.DRIVING;

    @Valid
    private List<LatLng> waypoints;

//    @Builder.Default
//    private Boolean optimizeWaypoints = false;
//
//    // Optional advanced features
//    private List<String> avoid; // ["tolls", "highways", "ferries"]
//    private String units; // "metric" or "imperial"
//    private String region; // "bd" for Bangladesh
//    private String language; // "en" or "bn"
}