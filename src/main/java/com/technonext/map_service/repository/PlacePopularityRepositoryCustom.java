package com.technonext.map_service.repository;

import com.technonext.map_service.model.entity.PlacePopularity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PlacePopularityRepositoryCustom {
    List<PlacePopularity> findPlacesWithUnsyncedPopularity();

    Page<PlacePopularity> search(
            String query,
            Pageable pageable
    );
}
