package com.technonext.map_service.model.dto.request;

import com.technonext.map_service.validation.ValidRouteRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for route calculation operations
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Route calculation request parameters")
@ValidRouteRequest // Custom validation annotation
public class RouteCalculationRequest {

    @NotNull(message = "Starting latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    @Schema(description = "Starting point latitude", example = "23.8100337", required = true)
    private Double fromLat;

    @NotNull(message = "Starting longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    @Schema(description = "Starting point longitude", example = "90.4164449", required = true)
    private Double fromLon;

    @NotNull(message = "Destination latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    @Schema(description = "Destination latitude", example = "23.8029085", required = true)
    private Double toLat;

    @NotNull(message = "Destination longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    @Schema(description = "Destination longitude", example = "90.422608", required = true)
    private Double toLon;

    @Pattern(regexp = "^(driving|walking|bicycling|cycling|transit)$",
            message = "Travel mode must be one of: driving, walking, bicycling, cycling, transit")
    @Schema(description = "Travel mode", example = "walking",
            allowableValues = {"driving", "walking", "bicycling", "cycling", "transit"},
            defaultValue = "walking")
    private String mode = "walking";
}