package com.technonext.map_service.repository;

import com.technonext.map_service.model.entity.PlaceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;


public interface PlaceRepository extends JpaRepository<PlaceEntity, Long> {
    Optional<PlaceEntity> findByPlaceId(String placeId);

    @Query("""
    SELECT p
    FROM PlaceEntity p
    WHERE p.popularitySyncedAt IS NULL
       OR p.popularitySyncedAt < p.popularityUpdatedAt
    ORDER BY p.popularityUpdatedAt ASC
""")
    List<PlaceEntity> findPlacesWithUnsyncedPopularity();

}
