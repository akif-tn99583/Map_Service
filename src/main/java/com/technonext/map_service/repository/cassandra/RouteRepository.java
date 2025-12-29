package com.technonext.map_service.repository.cassandra;

import com.technonext.map_service.model.entity.Route;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RouteRepository extends CassandraRepository<Route, UUID> {

}
