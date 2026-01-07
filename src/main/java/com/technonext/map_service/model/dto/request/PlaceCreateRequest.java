package com.technonext.map_service.model.dto.request;

import jakarta.validation.constraints.*;

public record PlaceCreateRequest(

        @NotBlank(message = "PlaceId is required")
        @Size(max = 128, message = "PlaceId must not exceed 128 characters")
        String placeId,

        @Size(max = 256, message = "Name must not exceed 256 characters")
        String name,

        @NotNull(message = "Latitude is required")
        @DecimalMin(value = "-90.0", inclusive = true, message = "Latitude must be >= -90.0")
        @DecimalMax(value = "90.0", inclusive = true, message = "Latitude must be <= 90.0")
        Double latitude,

        @NotNull(message = "Longitude is required")
        @DecimalMin(value = "-180.0", inclusive = true, message = "Longitude must be >= -180.0")
        @DecimalMax(value = "180.0", inclusive = true, message = "Longitude must be <= 180.0")
        Double longitude,

        @NotNull(message = "Popularity is required")
        @Min(value = 0, message = "Popularity must be >= 0")
        Integer popularity
) {}
