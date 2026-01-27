package com.technonext.map_service.service.impl;

import com.technonext.map_service.common.constant.ApplicationConstants;
import com.technonext.map_service.kafka.utils.PlacesKafkaProduceHelper;
import com.technonext.map_service.model.entity.MapLocation;
import com.technonext.map_service.model.entity.MigrationTask;
import com.technonext.map_service.model.enums.MigrationType;
import com.technonext.map_service.model.enums.TaskStatus;
import com.technonext.map_service.repository.MigrationTaskRepository;
import com.technonext.map_service.repository.cassandra.MapLocationsRepository;
import com.technonext.map_service.repository.projections.MapLocationPartitionProjection;
import com.technonext.map_service.service.DataManagementService;
import com.technonext.map_service.util.DateTimeUtils;
import com.technonext.map_service.util.WinnerDeduper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataManagementServiceImpl implements DataManagementService {
    private final MapLocationsRepository mapLocationsRepository;
    private final MigrationTaskRepository migrationTaskRepository;
    private final PlacesKafkaProduceHelper placesKafkaProduceHelper;

    @Value("${jobs.place-migration.data-size:#{100}}")
    private int chunkSize;

    private final Comparator<MapLocation> MAP_LOCATION_WINNER =
            Comparator
                    .comparing(MapLocation::getUpdatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed()
                    .thenComparing(MapLocation::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed()
                    .thenComparingInt(this::completenessScore).reversed()
                    .thenComparingLong(MapLocation::getWeekOfYear)
                    .thenComparingInt(MapLocation::getShard)
                    .thenComparing(MapLocation::getH3CellIndex, Comparator.nullsLast(String::compareTo))
                    .thenComparing(MapLocation::getNormalizedLatLong, Comparator.nullsLast(String::compareTo))
                    .thenComparing(MapLocation::getSource, Comparator.nullsLast(String::compareTo));

    private final WinnerDeduper<MapLocation, String> mapLocationDeduper = new WinnerDeduper<>(this::placeKey, MAP_LOCATION_WINNER);


    private int completenessScore(MapLocation mapLocation) {
        int score = 0;
        if (mapLocation.getName() != null && !mapLocation.getName().isBlank()) score += 3;
        if (mapLocation.getAddress() != null && !mapLocation.getAddress().isBlank()) score += 2;
        if (mapLocation.getCategories() != null && !mapLocation.getCategories().isEmpty()) score += 2;
        if (mapLocation.getLanguage() != null && !mapLocation.getLanguage().isBlank()) score += 1;
        return score;
    }

    private String placeKey(MapLocation mapLocation) {
        return StringUtils.defaultIfBlank(mapLocation.getGivenPlaceId(), null);
    }

    @Override
    public void migrateMapLocationsToElasticAsync() {
        var lastCompletedTask = migrationTaskRepository.findTopByTypeAndStatusOrderByIdDesc(MigrationType.PLACES,
                TaskStatus.COMPLETED);
        MigrationTask task = createMigrationTask(MigrationType.PLACES);
        Instant lastProcessTime = Instant.now();
        CompletableFuture.runAsync(() -> {
            doMigrateMapLocationsToElastic(lastCompletedTask.map(MigrationTask::getLastProcessedAt).orElse(null),
                    lastProcessTime);
        }).whenComplete((result, error) -> {
            if (Objects.nonNull(error)) {
                log.error("Error while migrating Whole Map Locations to Elastic", error);
                failMigrationTask(task, error.getMessage());
            } else {
                completeMigrationTask(task, lastProcessTime);
            }
        });
    }

    @Override
    public void migrateMapLocationsToElastic() {
        var lastCompletedTask = migrationTaskRepository.findTopByTypeAndStatusOrderByIdDesc(MigrationType.PLACES,
                TaskStatus.COMPLETED);
        var task = createMigrationTask(MigrationType.PLACES);
        try {
            Instant lastProcessTime = Instant.now();
            doMigrateMapLocationsToElastic(lastCompletedTask.map(MigrationTask::getLastProcessedAt).orElse(null),
                    lastProcessTime);
            completeMigrationTask(task, lastProcessTime);
        } catch (Exception e) {
            failMigrationTask(task, e.getMessage());
            throw e;
        }
    }

    @Override
    public void migrateWholeMapLocationsToElastic() {
        var task = createMigrationTask(MigrationType.PLACES);
        Instant lastProcessTime = Instant.now();
        CompletableFuture.runAsync(() -> doMigrateMapLocationsToElastic(null, lastProcessTime))
                .whenComplete((result, error) -> {
                    if (Objects.nonNull(error)) {
                        log.error("Error while migrating Whole Map Locations to Elastic", error);
                        failMigrationTask(task, error.getMessage());
                    } else {
                        completeMigrationTask(task, lastProcessTime);
                    }
                });
    }

    protected void doMigrateMapLocationsToElastic(Instant startTime, Instant endTime) {
        log.debug("Migrating from {} to {}", startTime, endTime);
        var startWeek = startTime != null ? DateTimeUtils.getWeekOfYearPartitionValue(startTime) : null;
        var endWeek = endTime != null ? DateTimeUtils.getWeekOfYearPartitionValue(endTime) : null;
        var weekOfYearsToProcess = mapLocationsRepository.findAllDistinctWeekOfYear()
                .stream()
                .map(MapLocationPartitionProjection::getWeekOfYear)
                .distinct()
                .filter(x -> (startWeek == null || x >= startWeek) && (endWeek == null || x <= endWeek))
                .collect(Collectors.toList());
        List<CompletableFuture<Void>> tasks = new ArrayList<>();
        if (Objects.equals(startWeek, endWeek)) {
            if (startWeek != null) {
                tasks.add(CompletableFuture.runAsync(() -> doMigrateMapLocationsToElastic(
                        (pageable, shard) -> mapLocationsRepository.findAllByWeekOfYearAndShardAndCreatedAtGreaterThanEqualAndCreatedAtLessThanEqual(startWeek, shard, startTime, endTime, pageable))));
            }
        } else {
            if (startTime != null) {
                weekOfYearsToProcess.remove(startWeek);
                tasks.add(CompletableFuture.runAsync(() -> doMigrateMapLocationsToElastic(
                        (pageable, shard) -> mapLocationsRepository.findAllByWeekOfYearAndShardAndCreatedAtGreaterThanEqual(startWeek, shard, startTime, pageable)
                )));
            }

            weekOfYearsToProcess.remove(endWeek);
            for (var week : weekOfYearsToProcess) {
                final Long finalWeek = week;
                tasks.add(CompletableFuture.runAsync(() -> doMigrateMapLocationsToElastic(
                        (pageable, shard) -> mapLocationsRepository.findAllByWeekOfYearAndShard(finalWeek, shard, pageable))));
            }

            if (endTime != null) {
                tasks.add(CompletableFuture.runAsync(() -> doMigrateMapLocationsToElastic(
                        (pageable, shard) -> mapLocationsRepository.findAllByWeekOfYearAndShardAndCreatedAtLessThanEqual(endWeek, shard, endTime, pageable)
                )));
            }
        }

        CompletableFuture.allOf(tasks.toArray(new CompletableFuture[0]))
                .join();
    }

    protected void doMigrateMapLocationsToElastic(BiFunction<Pageable, Integer, Slice<MapLocation>> mapLocationsProvider) {
        Slice<MapLocation> page;
        for (int i = 0; i < ApplicationConstants.CASSANDRA_SHARD_COUNT; i++) {
            Pageable pageable = PageRequest.of(0, chunkSize);
            do {
                page = mapLocationsProvider.apply(pageable, i);
                if (!page.isEmpty()) {
                    List<MapLocation> deduped = mapLocationDeduper.dedupe(page.getContent());
                    if (!deduped.isEmpty()) {
                        placesKafkaProduceHelper.producePlacesKafkaMessage(deduped);
                    }
                }
                if (page.hasNext()) {
                    pageable = page.nextPageable();
                }
            } while (page.hasNext());
        }
    }

    @Transactional
    protected MigrationTask createMigrationTask(MigrationType migrationType) {
        return migrationTaskRepository.save(MigrationTask.builder()
                .type(migrationType)
                .status(TaskStatus.RUNNING)
                .startAt(Instant.now())
                .build());
    }

    @Transactional
    protected void completeMigrationTask(MigrationTask migrationTask) {
        migrationTask.setCompletedAt(Instant.now());
        migrationTask.setStatus(TaskStatus.COMPLETED);
        migrationTaskRepository.save(migrationTask);
    }

    @Transactional
    protected void failMigrationTask(MigrationTask migrationTask, String failReason) {
        migrationTask.setFailReason(failReason);
        migrationTask.setStatus(TaskStatus.FAILED);
        migrationTaskRepository.save(migrationTask);
    }

    @Transactional
    protected void completeMigrationTask(MigrationTask migrationTask, Instant lastProcessTime) {
        migrationTask.setCompletedAt(Instant.now());
        migrationTask.setLastProcessedAt(lastProcessTime);
        migrationTask.setStatus(TaskStatus.COMPLETED);
        migrationTaskRepository.save(migrationTask);
    }


}
