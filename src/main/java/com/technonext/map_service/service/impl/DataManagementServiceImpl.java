package com.technonext.map_service.service.impl;

import com.technonext.map_service.kafka.data.PlaceData;
import com.technonext.map_service.kafka.producer.KafkaProducer;
import com.technonext.map_service.model.entity.MapLocations;
import com.technonext.map_service.model.entity.MigrationTask;
import com.technonext.map_service.model.enums.MigrationType;
import com.technonext.map_service.model.enums.PlaceCategory;
import com.technonext.map_service.model.enums.PlaceSource;
import com.technonext.map_service.model.enums.TaskStatus;
import com.technonext.map_service.repository.MigrationTaskRepository;
import com.technonext.map_service.repository.cassandra.MapLocationsRepository;
import com.technonext.map_service.service.DataManagementService;
import com.technonext.map_service.util.DateTimeUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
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
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataManagementServiceImpl implements DataManagementService {
    private final MapLocationsRepository mapLocationsRepository;
    private final MigrationTaskRepository migrationTaskRepository;
    private final KafkaProducer kafkaProducer;

    @Value("${spring.kafka.topics.places.name}")
    private String placesTopic;

    @Override
    public void migrateMapLocationsToElastic() {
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
                .filter(x -> (startWeek == null || x >= startWeek) && (endWeek == null || x <= endWeek))
                .collect(Collectors.toList());
        List<CompletableFuture<Void>> tasks = new ArrayList<>();
        if (startTime != null) {
            weekOfYearsToProcess.remove(startWeek);
            tasks.add(CompletableFuture.runAsync(() -> doMigrateMapLocationsToElastic(
                    pageable -> mapLocationsRepository.findAllByWeekOfYearAndCreatedAtGreaterThan(startWeek, startTime, pageable)
            )));
        }

        weekOfYearsToProcess.remove(endWeek);
        for (var week : weekOfYearsToProcess) {
            final Long finalWeek = week;
            tasks.add(CompletableFuture.runAsync(() -> doMigrateMapLocationsToElastic(
                    pageable -> mapLocationsRepository.findAllByWeekOfYear(finalWeek, pageable))));
        }

        if (endTime != null) {
            tasks.add(CompletableFuture.runAsync(() -> doMigrateMapLocationsToElastic(
                    pageable -> mapLocationsRepository.findAllByWeekOfYearAndCreatedAtLessThan(endWeek, endTime, pageable)
            )));
        }

        CompletableFuture.allOf(tasks.toArray(new CompletableFuture[0]))
                .whenComplete((result, error) -> {
                })
                .join();
    }

    protected void doMigrateMapLocationsToElastic(Function<Pageable, Slice<MapLocations>> mapLocationsProvider) {
        Slice<MapLocations> page;
        Pageable pageable = PageRequest.of(0, 10);
        do {
            page = mapLocationsProvider.apply(pageable);
            if (!page.isEmpty()) {
                kafkaProducer.send(placesTopic, page.stream()
                        .map(mapLocations -> PlaceData.builder()
                                .name(mapLocations.getName())
                                .address(mapLocations.getAddress())
                                .latitude(mapLocations.getLatitude().doubleValue())
                                .longitude(mapLocations.getLongitude().doubleValue())
                                .placeId(mapLocations.getPlaceId())
                                .source(PlaceSource.valueOf(mapLocations.getSource()))
                                .categories(mapLocations.getCategories().stream().map(PlaceCategory::valueOf).toList())
                                .h3CellIndexRes13(mapLocations.getH3CellIndex())
                                .language(mapLocations.getLanguage())
                                .build()
                        ).toList());
            }
            if (page.hasNext()) {
                pageable = page.nextPageable();
            }
        } while (page.hasNext());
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
