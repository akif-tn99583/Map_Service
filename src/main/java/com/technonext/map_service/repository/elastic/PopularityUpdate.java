package com.technonext.map_service.repository.elastic;

public record PopularityUpdate(
        String placeEsId,
        Integer popularity
) {}