package com.technonext.map_service.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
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

    @NotBlank(message = "Search query cannot be empty")
    @Size(min = 1, max = 200, message = "Search query must be between 1 and 200 characters")
    @Schema(description = "Search query text", example = "restaurant near Dhaka", required = true)
    private String query;

    @Pattern(regexp = "^[a-z]{2}$", message = "Language must be a valid ISO 639-1 code (e.g., en, bn)")
    @Schema(description = "Language code (ISO 639-1)", example = "en", defaultValue = "en")
    private String language = "en";

    @Min(value = 1, message = "Limit must be at least 1")
    @Max(value = 50, message = "Limit cannot exceed 50")
    @Schema(description = "Maximum results to return", example = "10", defaultValue = "10")
    private Integer limit = 10;
}