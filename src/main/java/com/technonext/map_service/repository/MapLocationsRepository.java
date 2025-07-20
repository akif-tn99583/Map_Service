package com.technonext.map_service.repository;

import com.technonext.map_service.model.entity.MapLocations;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface MapLocationsRepository extends CassandraRepository<MapLocations, UUID> {
}
