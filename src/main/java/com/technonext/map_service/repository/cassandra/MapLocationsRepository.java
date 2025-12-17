package com.technonext.map_service.repository.cassandra;

import com.technonext.map_service.model.entity.MapLocations;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.UUID;

@Repository
public interface MapLocationsRepository extends CassandraRepository<MapLocations, UUID> {
    Slice<MapLocations> findAllByCreatedAtBetween(Instant start, Instant end, Pageable pageable);

    Slice<MapLocations> findAllByCreatedAtLessThan(Instant time, Pageable pageable);
}
