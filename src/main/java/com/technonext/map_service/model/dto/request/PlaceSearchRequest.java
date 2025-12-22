package com.technonext.map_service.model.dto.request;

import com.technonext.map_service.model.params.PlaceSearchParams;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for place search operations
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Place search request parameters")
public class PlaceSearchRequest {

    @NotBlank(message = "Search query cannot be blank")
    @Size(min = 2, max = 20, message = "Search query must be between 2 and 20 characters")
    private String query;

    @Pattern(regexp = "^[a-z]{2}$", message = "Language must be a valid ISO 639-1 code")
    private String language = "en";

    @Min(value = 1, message = "Limit must be at least 1")
    @Max(value = 5, message = "Limit cannot exceed 5")
    private Integer limit = 1;

    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    private Double lat;

    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    private Double lon;

    public PlaceSearchParams toPlaceSearchParams() {
        return PlaceSearchParams.builder()
                .term(query)
                .longitude(lon)
                .latitude(lat)
                .language(language)
                .limit(limit)
                .build();
    }
}