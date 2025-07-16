package com.technonext.map_service.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;

/**
 * Request DTO for place search operations
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Place search request parameters")
public class PlaceSearchRequest {

    @NotBlank(message = "Search query cannot be blank")
    @Size(min = 2, max = 100, message = "Search query must be between 2 and 100 characters")
    private String query;

    @Pattern(regexp = "^[a-z]{2}$", message = "Language must be a valid ISO 639-1 code")
    private String language = "en";

    @Min(value = 1, message = "Limit must be at least 1")
    @Max(value = 5, message = "Limit cannot exceed 5")
    private Integer limit = 5;
}