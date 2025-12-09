package com.technonext.map_service.repository.elastic;

import com.technonext.map_service.model.entity.Place;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface PlaceRepository extends ElasticsearchRepository<Place,String>, PlaceRepositoryCustom {
}
