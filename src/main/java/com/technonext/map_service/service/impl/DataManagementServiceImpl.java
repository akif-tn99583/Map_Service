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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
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

    @Override
    public void migrateMapLocationsToElasticAsync() {
        var lastCompletedTask = migrationTaskRepository.findTopByTypeAndStatusOrderByIdDesc(MigrationType.PLACES, TaskStatus.COMPLETED);
        var task = createMigrationTask(MigrationType.PLACES);
        CompletableFuture.runAsync(() -> {
            doMigrateMapLocationsToElastic(lastCompletedTask.map(MigrationTask::getCompletedAt).orElse(null), Instant.now());
        }).whenComplete((result, error) -> {
            if (Objects.nonNull(error)) {
                log.error("Error while migrating Whole Map Locations to Elastic", error);
                failMigrationTask(task, error.getMessage());
            } else {
                completeMigrationTask(task);
            }
        });
    }

    @Override
    public void migrateMapLocationsToElastic() {
        var lastCompletedTask = migrationTaskRepository.findTopByTypeAndStatusOrderByIdDesc(MigrationType.PLACES, TaskStatus.COMPLETED);
        var task = createMigrationTask(MigrationType.PLACES);
        try {
            doMigrateMapLocationsToElastic(lastCompletedTask.map(MigrationTask::getCompletedAt).orElse(null), Instant.now());
            completeMigrationTask(task);
        } catch (Exception e) {
            failMigrationTask(task, e.getMessage());
            throw e;
        }
    }

    @Override
    public void migrateWholeMapLocationsToElastic() {
        var task = createMigrationTask(MigrationType.PLACES);
        CompletableFuture.runAsync(() -> doMigrateMapLocationsToElastic(null, Instant.now()))
                .whenComplete((result, error) -> {
                    if (Objects.nonNull(error)) {
                        log.error("Error while migrating Whole Map Locations to Elastic", error);
                        failMigrationTask(task, error.getMessage());
                    } else {
                        completeMigrationTask(task);
                    }
                });
    }

    protected void doMigrateMapLocationsToElastic(Instant startTime, Instant endTime) {
        var startWeek = startTime != null ? DateTimeUtils.getWeekOfYearPartitionValue(startTime) : null;
        var endWeek = endTime != null ? DateTimeUtils.getWeekOfYearPartitionValue(endTime) : null;
        var weekOfYearsToProcess = mapLocationsRepository.findAllDistinctWeekOfYear()
                .stream()
                .map(MapLocationPartitionProjection::getWeekOfYear)
                .distinct()
                .filter(x -> (startWeek == null || x >= startWeek) && (endWeek == null || x <= endWeek))
                .collect(Collectors.toList());
        List<CompletableFuture<Void>> tasks = new ArrayList<>();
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

        CompletableFuture.allOf(tasks.toArray(new CompletableFuture[0]))
                .whenComplete((result, error) -> {
                })
                .join();
    }

    protected void doMigrateMapLocationsToElastic(BiFunction<Pageable, Integer, Slice<MapLocation>> mapLocationsProvider) {
        Slice<MapLocation> page;
        for (int i = 0; i < ApplicationConstants.CASSANDRA_SHARD_COUNT; i++) {
            Pageable pageable = PageRequest.of(0, 10);
            do {
                page = mapLocationsProvider.apply(pageable, i);
                if (!page.isEmpty()) {
                    placesKafkaProduceHelper.producePlacesKafkaMessage(page.getContent());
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
}
