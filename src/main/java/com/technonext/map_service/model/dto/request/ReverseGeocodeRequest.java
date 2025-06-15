package com.technonext.map_service.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;

/**
 * Request DTO for reverse geocoding operations
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Reverse geocoding request parameters")
public class ReverseGeocodeRequest {

    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    @Schema(description = "Latitude coordinate", example = "23.8103", required = true)
    private Double lat;

    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    @Schema(description = "Longitude coordinate", example = "90.4125", required = true)
    private Double lon;

    @Pattern(regexp = "^[a-z]{2}$", message = "Language must be a valid ISO 639-1 code (e.g., en, bn)")
    @Schema(description = "Language code (ISO 639-1)", example = "en", defaultValue = "en")
    private String language = "en";
}

