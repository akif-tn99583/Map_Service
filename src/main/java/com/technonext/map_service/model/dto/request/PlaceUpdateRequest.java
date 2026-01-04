package com.technonext.map_service.model.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record PlaceUpdateRequest(

        @Size(max = 256, message = "Name must not exceed 256 characters")
        String name,

        @Min(value = -90, message = "Latitude must be >= -90")
        @Max(value = 90, message = "Latitude must be <= 90")
        Double latitude,

        @Min(value = -180, message = "Longitude must be >= -180")
        @Max(value = 180, message = "Longitude must be <= 180")
        Double longitude,

        @Min(value = 0, message = "Popularity must be >= 0")
        Integer popularity
) {}
