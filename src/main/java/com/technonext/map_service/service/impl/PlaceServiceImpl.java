package com.technonext.map_service.service.impl;

import com.technonext.map_service.config.MapProviderConfig;
import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.dto.request.PlaceSearchRequest;
import com.technonext.map_service.model.dto.request.ReverseGeocodeRequest;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.entity.Place;
import com.technonext.map_service.model.params.PlaceSearchParams;
import com.technonext.map_service.repository.elastic.PlaceRepository;
import com.technonext.map_service.service.PlaceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlaceServiceImpl implements PlaceService {
    private final PlaceRepository placeRepository;
    private final MapProviderConfig config;

    @Override
    public CompletableFuture<List<LocationMarker>> geocode(PlaceSearchRequest request) {
        if (!config.getLocalDb().isGeocode()) {
            log.info("Local DB is disabled for geocode");
            return CompletableFuture.failedFuture(new ServiceException("Local DB disabled"));
        }

        return CompletableFuture.supplyAsync(() -> {
            List<LocationMarker> results = placeRepository.searchPlaces(PlaceSearchParams.builder()
                            .limit(request.getLimit())
                            .term(request.getQuery())
                            .language(request.getLanguage())
                            .latitude(request.getLat())
                            .longitude(request.getLon())
                            .build())
                    .stream()
                    .map(this::getLocationMarker)
                    .toList();

            if (results.isEmpty()) {
                throw new ServiceException("No data found in local DB", null);
            }

            return results;
        });
    }

    @Override
    public List<LocationMarker> searchPlaces(PlaceSearchRequest request) {
        if (!config.getLocalDb().isGeocode()) {
            log.info("Local DB is not configured for geocode");
            return Collections.emptyList();
        }

        List<LocationMarker> results = placeRepository.searchPlaces(PlaceSearchParams.builder()
                        .limit(request.getLimit())
                        .term(request.getQuery())
                        .language(request.getLanguage())
                        .latitude(request.getLat())
                        .longitude(request.getLon())
                        .build())
                .stream()
                .map(this::getLocationMarker)
                .toList();

//        if (results.isEmpty()) {
//            throw new ServiceException("No data found in local DB", null);
//        }

        return results;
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
        if (!config.getLocalDb().isGeocode()) {
            log.info("Local DB is not configured for reverse-geocode");
            return null;
        }

        return placeRepository.findPlaceByLocation(new GeoPoint(request.getLat(), request.getLon()), 1)
                .map(this::getLocationMarker)
//                .orElseThrow(() -> new ServiceException("No Place found", null));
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
}
