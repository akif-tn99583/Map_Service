package com.technonext.map_service.service.impl;

import com.technonext.map_service.common.constant.ApplicationConstants;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.entity.MapLocation;
import com.technonext.map_service.model.enums.PlaceCategory;
import com.technonext.map_service.repository.cassandra.MapLocationsRepository;
import com.technonext.map_service.service.H3Service;
import com.technonext.map_service.service.LocalMapService;
import com.technonext.map_service.util.DateTimeUtils;
import com.technonext.map_service.util.GeoUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LocalDbMapServiceImpl implements LocalMapService {

    private final H3Service h3Service;
    private final MapLocationsRepository mapLocationsRepository;
    @Qualifier("taskExecutor")
    private final TaskExecutor taskExecutor;

    @Override
    public void writeToLocalDbAsync(List<LocationMarker> locationMarkers) {
        CompletableFuture.runAsync(() -> {
            try {
                List<MapLocation> mapLocations = locationMarkers.stream()
                        .map(this::convertToMapLocation)
                        .toList();

                mapLocationsRepository.saveAll(mapLocations);

                log.info("Location data saved to ScyllaDB successfully");
            } catch (Exception e) {
                log.error("Error saving location data to ScyllaDB", e);
            }
        }, taskExecutor);

    }

    private MapLocation convertToMapLocation(LocationMarker marker) {

        Instant creationTime = Instant.now();
        var placeId = StringUtils.defaultIfBlank(marker.getPlaceId(), StringUtils.EMPTY);
        return MapLocation.builder()
                .longitude(GeoUtils.convertToSixDecimalPlaces(marker.getLng()))
                .latitude(GeoUtils.convertToSixDecimalPlaces(marker.getLat()))
                .address(marker.getAddress())
//                .placeId(StringUtil.EMPTY_STRING)
                .givenPlaceId(placeId)
                .source(marker.getSource().toString())
                .categories(convertCategories(marker))
                .normalizedLatLong(GeoUtils.generateNormalizedLatLong(marker))
                .createdAt(creationTime)
                .updatedAt(creationTime)
                .h3CellIndex(h3Service.getCellIndexFromLatLon(marker.getLat(), marker.getLng()))
                .weekOfYear(DateTimeUtils.getWeekOfYearPartitionValue(creationTime))
                .shard(Math.floorMod(placeId.hashCode(), ApplicationConstants.CASSANDRA_SHARD_COUNT) )
                .name(marker.getName())
                .build();
    }

    private List<String> convertCategories(LocationMarker marker) {
        return marker.getCategory().stream()
                .map(PlaceCategory::name)
                .collect(Collectors.toList());
    }
}