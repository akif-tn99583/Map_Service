package com.technonext.map_service.model.dto.response;

import java.time.Instant;

public record PlaceResponse(
        String placeId,
        String name,
        Double latitude,
        Double longitude,
        Integer popularity,
        Instant popularityUpdatedAt,
        Instant popularitySyncedAt,
        Instant createdAt,
        Instant updatedAt,
        String createdBy,
        String updatedBy
) {}