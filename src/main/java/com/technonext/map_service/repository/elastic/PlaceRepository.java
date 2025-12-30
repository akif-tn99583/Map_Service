package com.technonext.map_service.repository.elastic;

import com.technonext.map_service.model.entity.Place;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.Collection;
import java.util.List;

public interface PlaceRepository extends ElasticsearchRepository<Place,String>, PlaceRepositoryCustom {

    List<Place> findAllByPlaceIdIn(Collection<String> placeIds);

    boolean existsByPlaceId(String placeId);

    void updatePopularity(String placeId, Integer popularity);
}
