package com.technonext.map_service.repository.elastic;

import com.technonext.map_service.model.entity.Place;
import com.technonext.map_service.model.params.PlaceSearchParams;

import java.util.List;

public interface PlaceRepositoryCustom {
    List<Place> searchPlaces(PlaceSearchParams searchParams);
}
