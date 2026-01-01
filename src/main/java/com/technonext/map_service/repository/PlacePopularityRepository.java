package com.technonext.map_service.repository;

import com.technonext.map_service.model.entity.PlacePopularity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlacePopularityRepository extends JpaRepository<PlacePopularity, Long>, PlacePopularityRepositoryCustom {
    Optional<PlacePopularity> findByPlaceId(String placeId);

//    @Query("""
//    SELECT p
//    FROM PlacePopularity p
//    WHERE p.popularitySyncedAt IS NULL
//       OR p.popularitySyncedAt < p.popularityUpdatedAt
//    ORDER BY p.popularityUpdatedAt ASC
//""")
//    List<PlacePopularity> findPlacesWithUnsyncedPopularity();

}
