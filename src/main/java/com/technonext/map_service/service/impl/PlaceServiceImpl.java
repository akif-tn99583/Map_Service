package com.technonext.map_service.service.impl;

import com.technonext.map_service.config.MapProviderConfig;
import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.dto.request.ReverseGeocodeRequest;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.entity.Place;
import com.technonext.map_service.kafka.data.PlaceData;
import com.technonext.map_service.model.params.PlaceSearchParams;
import com.technonext.map_service.repository.elastic.PlaceRepository;
import com.technonext.map_service.service.PlaceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlaceServiceImpl implements PlaceService {
    private final PlaceRepository placeRepository;
    private final MapProviderConfig config;
    @Qualifier("taskExecutor")
    private final TaskExecutor taskExecutor;

    @Override
    public CompletableFuture<List<LocationMarker>> geocode(PlaceSearchParams params) {
        if (!config.getLocalDb().isGeocode()) {
            log.info("Local DB is disabled for geocode");
            return CompletableFuture.failedFuture(new ServiceException("Local DB disabled"));
        }

        return CompletableFuture.supplyAsync(() -> {
            List<LocationMarker> results = placeRepository.searchPlaces(params)
                    .stream()
                    .map(this::getLocationMarker)
                    .toList();

            if (results.isEmpty()) {
                throw new ServiceException("No data found in local DB", null);
            }

            return results;
        }, taskExecutor);
    }

    @Override
    public List<LocationMarker> searchPlaces(PlaceSearchParams params) {
        if (!config.getLocalDb().isGeocode()) {
            log.info("Local DB is not configured for geocode");
            return Collections.emptyList();
        }

        return placeRepository.searchPlaces(params)
                .stream()
                .map(this::getLocationMarker)
                .toList();
    }

    @Override
    public CompletableFuture<LocationMarker> reverseGeocode(ReverseGeocodeRequest request) {
        if (!config.getLocalDb().isReverseGeocode()) {
            log.info("Local DB is disabled for reverse geocode");
            return CompletableFuture.failedFuture(new ServiceException("Local DB disabled"));
        }

        return CompletableFuture.supplyAsync(() -> placeRepository
                .findPlaceByLocation(new GeoPoint(request.getLat(), request.getLon()), 1)
                .map(this::getLocationMarker)
                .orElseThrow(() -> new ServiceException("No Place found", null))
        );
    }

    @Override
    public LocationMarker getPlaceByLocation(ReverseGeocodeRequest request) {
        if (!config.getLocalDb().isReverseGeocode()) {
            log.info("Local DB is not configured for reverse-geocode");
            return null;
        }

        return placeRepository.findPlaceByLocation(new GeoPoint(request.getLat(), request.getLon()), 1)
                .map(this::getLocationMarker)
                .orElse(null);
    }

    private LocationMarker getLocationMarker(Place place) {
        return LocationMarker.builder()
                .placeId(place.getId())
                .lat(place.getLocation().getLat())
                .lng(place.getLocation().getLon())
                .category(place.getCategories())
                .source(place.getSource())
                .address(place.getAddress())
                .name(place.getName())
                .build();
    }

    @Override
    public void savePlaces(List<PlaceData> placesData) {
        if (placesData.isEmpty()) {
            return;
        }

        Map<String, Place> existingPlaceMap = placeRepository.findAllByPlaceIdIn(placesData.stream()
                        .map(PlaceData::getPlaceId)
                        .collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(Place::getPlaceId, Function.identity(), (a, b) -> b));

        List<Place> placesToSave = new ArrayList<>();
        Instant now = Instant.now();
        for (PlaceData placeData : placesData) {
            Place place = existingPlaceMap.getOrDefault(placeData.getPlaceId(), new Place(placeData.getPlaceId()));
            place.setName(placeData.getName());
            place.setAddress(placeData.getAddress());
            place.setSuggest(placeData.getName());
            place.setLocation(new GeoPoint(placeData.getLatitude(), placeData.getLongitude()));
            place.setCategories(placeData.getCategories());
            place.setSource(placeData.getSource());
            place.setLanguage(placeData.getLanguage());
            place.setPopularity(placeData.getPopularity());
            if (!place.isPersisted()) {
                place.setCreatedAt(now);
            }
            place.setUpdatedAt(now);
            place.setH3CellIndexRes13(placeData.getH3CellIndexRes13());
            placesToSave.add(place);
        }

        try {
            placeRepository.saveAll(placesToSave);
        } catch (Exception e) {
            log.error("Error saving data in Elastic DB!!", e);
        }
    }
}
