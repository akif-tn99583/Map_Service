package com.technonext.map_service.repository.cassandra;

import com.technonext.map_service.model.entity.MapLocation;
import com.technonext.map_service.repository.projections.MapLocationPartitionProjection;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface MapLocationsRepository extends CassandraRepository<MapLocation, UUID> {
    Slice<MapLocation> findAllByWeekOfYearAndShard(long weekOfYear, int shard, Pageable pageable);

    Slice<MapLocation> findAllByWeekOfYearAndShardAndCreatedAtLessThanEqual(long weekOfYear, int shard, Instant endTime, Pageable pageable);

    Slice<MapLocation> findAllByWeekOfYearAndShardAndCreatedAtGreaterThanEqual(long weekOfYear, int shard, Instant startTime, Pageable pageable);

    Slice<MapLocation> findAllByWeekOfYearAndShardAndCreatedAtGreaterThanEqualAndCreatedAtLessThanEqual(
            long weekOfYear, int shard, Instant startTime, Instant endTime, Pageable pageable
    );

    @Query("SELECT DISTINCT week_of_year, shard FROM map_locations")
    List<MapLocationPartitionProjection> findAllDistinctWeekOfYear();
}
