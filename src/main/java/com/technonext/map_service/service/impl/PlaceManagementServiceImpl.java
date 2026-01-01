package com.technonext.map_service.service.impl;

import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.common.PaginatedResponse;
import com.technonext.map_service.model.dto.request.PlaceCreateRequest;
import com.technonext.map_service.model.dto.request.PlaceUpdateRequest;
import com.technonext.map_service.model.dto.response.PlaceResponse;
import com.technonext.map_service.model.entity.PlacePopularity;
import com.technonext.map_service.repository.PlacePopularityRepository;
import com.technonext.map_service.service.PlaceManagementService;
import com.technonext.map_service.service.PlacePopularitySyncService;
import com.technonext.map_service.service.event.PlacePopularityChangedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.task.TaskExecutor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class PlaceManagementServiceImpl implements PlaceManagementService {

    private final PlacePopularityRepository placeRepository;
    private final PlacePopularitySyncService placePopularitySyncService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    @Override
    public PlaceResponse create(PlaceCreateRequest request) {
        log.info("Creating place with placeId={}", request.placeId());

        if (placeRepository.findByPlaceId(request.placeId()).isPresent()) {
            throw new ServiceException(
                    "Place already exists with placeId=" + request.placeId()
            );
        }

        PlacePopularity entity = PlacePopularity.builder()
                .placeId(request.placeId())
                .name(request.name())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .popularity(request.popularity())
                .popularityUpdatedAt(LocalDateTime.now())
                .build();

        PlacePopularity saved = placeRepository.save(entity);

        eventPublisher.publishEvent(
                new PlacePopularityChangedEvent(saved.getPlaceId())
        );



        log.info("Place created successfully with placeId={}", saved.getPlaceId());
        return toResponse(saved);
    }

    @Transactional
    @Override
    public PlaceResponse update(String placeId, PlaceUpdateRequest request) {
        log.info("Updating place with placeId={}", placeId);

        PlacePopularity entity = placeRepository.findByPlaceId(placeId)
                .orElseThrow(() ->
                        new ServiceException("Place not found with placeId=" + placeId)
                );

        entity.setName(request.name());
        entity.setLatitude(request.latitude());
        entity.setLongitude(request.longitude());
        entity.setPopularity(request.popularity());
        entity.setPopularityUpdatedAt(LocalDateTime.now());

        PlacePopularity saved = placeRepository.save(entity);

        eventPublisher.publishEvent(
                new PlacePopularityChangedEvent(saved.getPlaceId())
        );



        log.info("Place updated successfully with placeId={}", placeId);
        return toResponse(saved);
    }

    @Override
    public PlaceResponse getByPlaceId(String placeId) {
        log.debug("Fetching place with placeId={}", placeId);

        PlacePopularity entity = placeRepository.findByPlaceId(placeId)
                .orElseThrow(() ->
                        new ServiceException("Place not found with placeId=" + placeId)
                );

        return toResponse(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginatedResponse<PlaceResponse> getAll(Pageable pageable) {
        log.debug("Fetching places with pagination: page={}, size={}",
                pageable.getPageNumber(), pageable.getPageSize());

        Page<PlaceResponse> page = placeRepository
                .findAll(pageable)
                .map(this::toResponse);

        return PaginatedResponse.from(page);
    }

    @Override
    public void deleteByPlaceId(String placeId) {
        log.warn("Deleting place with placeId={}", placeId);

        PlacePopularity entity = placeRepository.findByPlaceId(placeId)
                .orElseThrow(() ->
                        new ServiceException("Place not found with placeId=" + placeId)
                );

        placeRepository.delete(entity);

        log.info("Place deleted successfully with placeId={}", placeId);
    }

    private PlaceResponse toResponse(PlacePopularity entity) {
        return new PlaceResponse(
                entity.getPlaceId(),
                entity.getName(),
                entity.getLatitude(),
                entity.getLongitude(),
                entity.getPopularity(),
                entity.getPopularityUpdatedAt(),
                entity.getPopularitySyncedAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getCreatedBy(),
                entity.getUpdatedBy()
        );
    }
}
