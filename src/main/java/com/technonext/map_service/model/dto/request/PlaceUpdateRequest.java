package com.technonext.map_service.model.dto.request;

public record PlaceUpdateRequest (
    String name,
    Double latitude,
    Double longitude,
    Integer popularity
) {}
