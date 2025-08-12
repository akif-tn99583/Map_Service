package com.technonext.map_service.repository;

import com.technonext.map_service.model.entity.ZoneWisePickUp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ZoneWisePickUpRepository extends JpaRepository<ZoneWisePickUp, String> {

}
