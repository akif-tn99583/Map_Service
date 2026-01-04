package com.technonext.map_service.repository.elastic;

import com.technonext.map_service.model.entity.Place;
import com.technonext.map_service.model.params.PlaceSearchParams;
import com.technonext.map_service.repository.params.PopularityUpdate;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface PlaceRepositoryCustom {
    List<Place> searchPlaces(PlaceSearchParams searchParams);
    Optional<Place> findPlaceByLocation(GeoPoint location, double radiusInKm);
    List<String> findExistingPlaceIds(Collection<String> placeIds);
    Map<String, String> findEsIdByPlaceIds(Collection<String> placeIds);
    String findEsIdByPlaceId(String placeId);
    void bulkUpdatePopularity(List<PopularityUpdate> updates);
    void updatePopularity(String placeId, Integer popularity);

}
