package com.technonext.map_service.repository.cassandra;

import com.technonext.map_service.model.entity.MapLocations;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface MapLocationsRepository extends CassandraRepository<MapLocations, UUID> {
    Slice<MapLocations> findAllByWeekOfYearAndShard(long weekOfYear, int shard, Pageable pageable);

    Slice<MapLocations> findAllByWeekOfYearAndCreatedAtLessThanEqualAndShard(long weekOfYear, int shard, Instant endTime, Pageable pageable);

    Slice<MapLocations> findAllByWeekOfYearAndCreatedAtGreaterThanEqualAndShard(long weekOfYear, int shard, Instant startTime, Pageable pageable);

    @Query("SELECT DISTINCT week_of_year FROM maplocations")
    List<Long> findAllDistinctWeekOfYear();
}
