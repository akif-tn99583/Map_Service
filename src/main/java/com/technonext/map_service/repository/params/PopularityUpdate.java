package com.technonext.map_service.repository.params;

public record PopularityUpdate(
        String placeEsId,
        Integer popularity
) {}