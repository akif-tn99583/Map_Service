package com.technonext.map_service.repository;

import com.technonext.map_service.model.entity.GeoCoding;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GeoCodingRepository extends JpaRepository<GeoCoding, Long> {

    Boolean existsByNormalizedLatLon(String normalizedLatLon);

    List<GeoCoding> findAllByNameStartingWithIgnoringCase(String name, Limit limit);

    GeoCoding findByNormalizedLatLon(String normalizedLatLon);

    List<GeoCoding> findAllByNormalizedLatLonIn(List<String> normalizedLatLons);
}
