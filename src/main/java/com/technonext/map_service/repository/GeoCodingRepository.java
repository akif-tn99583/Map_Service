package com.technonext.map_service.repository;

import com.technonext.map_service.model.entity.GeoCoding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GeoCodingRepository extends JpaRepository<GeoCoding,Long> {

}
