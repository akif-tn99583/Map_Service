package com.technonext.map_service.repository;

import com.technonext.map_service.model.entity.GeoCoding;
import org.springframework.data.cassandra.repository.AllowFiltering;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public interface GeoCodingRepository extends CassandraRepository<GeoCoding, UUID> {

    Boolean existsByNormalizedLatLon(String normalizedLatLon);

    List<GeoCoding> findAllByNameStartingWith(String name, Limit limit);

    GeoCoding findByNormalizedLatLon(String normalizedLatLon);

    //Todo: need to check if this is working fine
    @AllowFiltering
    List<GeoCoding> findAllByNormalizedLatLonIn(Collection<String> normalizedLatLons);
}
