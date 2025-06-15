package com.technonext.map_service.repository;

import com.technonext.map_service.model.entity.ZoneWisePickUp;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ZoneWisePickUpRepository extends CassandraRepository<ZoneWisePickUp, String> {

}
