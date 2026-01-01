package com.technonext.map_service.repository;

import com.technonext.map_service.model.entity.PlacePopularity;

import java.util.List;

public interface PlacePopularityRepositoryCustom {
    List<PlacePopularity> findPlacesWithUnsyncedPopularity();
}
