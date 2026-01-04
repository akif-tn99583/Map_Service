package com.technonext.map_service.repository.cassandra;

import com.technonext.map_service.model.entity.RouteSegment;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RouteSegmentRepository extends CassandraRepository<RouteSegment, UUID> {
}
