package com.technonext.map_service.model.dto.response;

import java.time.LocalDateTime;

public record PlaceResponse(
        String placeId,
        String name,
        Double latitude,
        Double longitude,
        Integer popularity,
        LocalDateTime popularityUpdatedAt,
        LocalDateTime popularitySyncedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        String createdBy,
        String updatedBy
) {}