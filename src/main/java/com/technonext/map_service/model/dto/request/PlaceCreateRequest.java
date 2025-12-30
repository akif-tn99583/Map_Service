package com.technonext.map_service.model.dto.request;

import jakarta.validation.constraints.*;

public record PlaceCreateRequest(

        @NotBlank(message = "placeId is required")
        @Size(max = 128, message = "placeId must not exceed 128 characters")
        String placeId,

        @Size(max = 256, message = "name must not exceed 256 characters")
        String name,

        @NotNull(message = "latitude is required")
        @DecimalMin(value = "-90.0", inclusive = true, message = "latitude must be >= -90.0")
        @DecimalMax(value = "90.0", inclusive = true, message = "latitude must be <= 90.0")
        Double latitude,

        @NotNull(message = "longitude is required")
        @DecimalMin(value = "-180.0", inclusive = true, message = "longitude must be >= -180.0")
        @DecimalMax(value = "180.0", inclusive = true, message = "longitude must be <= 180.0")
        Double longitude,

        @NotNull(message = "popularity is required")
        @Min(value = 0, message = "popularity must be >= 0")
        Integer popularity
) {}
