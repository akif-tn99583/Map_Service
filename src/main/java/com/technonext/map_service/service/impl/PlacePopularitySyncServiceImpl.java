package com.technonext.map_service.service.impl;

import com.technonext.map_service.model.entity.PlacePopularity;
import com.technonext.map_service.repository.PlacePopularityRepository;
import com.technonext.map_service.repository.elastic.PlaceRepository;
import com.technonext.map_service.repository.elastic.PopularityUpdate;
import com.technonext.map_service.service.PlacePopularitySyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class PlacePopularitySyncServiceImpl implements PlacePopularitySyncService {

    private final PlaceRepository elasticPlaceRepository;
    private final PlacePopularityRepository popularityRepository;

    @Override
    @Transactional
    public void syncPending() {
        List<PlacePopularity> pending =
                popularityRepository.findPlacesWithUnsyncedPopularity();

        if (pending.isEmpty()) {
            return;
        }

        List<String> placeIds = pending.stream()
                .map(PlacePopularity::getPlaceId)
                .toList();

        List<String> existingPlaceIds =
                elasticPlaceRepository.findExistingPlaceIds(placeIds);

        if (existingPlaceIds.isEmpty()) {
            return;
        }

        List<PopularityUpdate> updates = pending.stream()
                .filter(p -> existingPlaceIds.contains(p.getPlaceId()))
                .map(p -> new PopularityUpdate(p.getPlaceId(), p.getPopularity()))
                .toList();

        if (updates.isEmpty()) {
            return;
        }

        elasticPlaceRepository.bulkUpdatePopularity(updates);

        LocalDateTime now = LocalDateTime.now();
        pending.stream()
                .filter(p -> existingPlaceIds.contains(p.getPlaceId()))
                .forEach(p -> p.setPopularitySyncedAt(now));

        popularityRepository.saveAll(pending);
    }


    @Override
    @Transactional
    public void syncByPlaceId(String placeId) {
        popularityRepository.findByPlaceId(placeId)
                .ifPresent(this::syncIfExistsInEs);
    }

    @Override
    @Transactional
    public void syncAll() {
        List<PlacePopularity> all =
                popularityRepository.findAll();

        if (all.isEmpty()) {
            return;
        }

        List<PopularityUpdate> updates = all.stream()
                .map(p -> new PopularityUpdate(p.getPlaceId(), p.getPopularity()))
                .toList();

        elasticPlaceRepository.bulkUpdatePopularity(updates);

        LocalDateTime now = LocalDateTime.now();
        all.forEach(p -> p.setPopularitySyncedAt(now));

        popularityRepository.saveAll(all);
    }


    private void syncIfExistsInEs(PlacePopularity place) {
        String esId = elasticPlaceRepository.findEsIdByPlaceId(place.getPlaceId());
        if (esId == null) {
            log.debug("Place not found in ES, skipping placeId={}", place.getPlaceId());
            return;
        }

        elasticPlaceRepository.updatePopularity(
                esId,
                place.getPopularity()
        );

        place.setPopularitySyncedAt(LocalDateTime.now());
        popularityRepository.save(place);

        log.info("Popularity synced for placeId={}", place.getPlaceId());
    }

    // single force sync remove later if not required
    private void forceSync(PlacePopularity place) {
        String esId = elasticPlaceRepository.findEsIdByPlaceId(place.getPlaceId());
        if (esId == null) {
            log.debug("Place not found in ES, skipping force sync placeId={}", place.getPlaceId());
            return;
        }

        elasticPlaceRepository.updatePopularity(
                place.getPlaceId(),
                place.getPopularity()
        );

        place.setPopularitySyncedAt(LocalDateTime.now());
        popularityRepository.save(place);
    }
}
