package com.technonext.map_service.model.dto.request;

import com.technonext.map_service.model.params.PlaceSearchParams;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SuggestedLocationsRequest {
    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    private Double lat;

    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    private Double lon;

    @Min(value = 1, message = "Limit must be at least 1")
    @Max(value = 5, message = "Limit cannot exceed 5")
    private Integer limit = 5;

    @Pattern(regexp = "^[a-z]{2}$", message = "Language must be a valid ISO 639-1 code")
    private String language = "en";

    public PlaceSearchParams toPlaceSearchParams() {
        return PlaceSearchParams.builder()
                .longitude(lon)
                .latitude(lat)
                .language(language)
                .limit(limit)
                .build();
    }
}
