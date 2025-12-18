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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;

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
        BiFunction<Instant, Pageable, Slice<MapLocations>> dataProvider = lastCompletedTask.
                <BiFunction<Instant, Pageable, Slice<MapLocations>>>map(
                        migrationTask ->
                                (endTime, pageable) -> mapLocationsRepository.findAllByCreatedAtBetween(migrationTask.getCompletedAt(), endTime, pageable)
        ).orElseGet(() -> mapLocationsRepository::findAllByCreatedAtLessThan);
        var task = createMigrationTask(MigrationType.PLACES);
        CompletableFuture.runAsync(() -> {
            doMigrateMapLocationsToElastic(dataProvider);
        }).whenComplete((result, error) -> {
            if (Objects.nonNull(error)) {
                log.error("Error while migrating Whole Map Locations to Elastic", error);
                failMigrationTask(task, error.getMessage());
            } else {
                completeMigrationTask(task);
            }
        });

        completeMigrationTask(task);
    }

    @Override
    public void migrateWholeMapLocationsToElastic() {
        var task = createMigrationTask(MigrationType.PLACES);
        CompletableFuture.runAsync(() -> {
            doMigrateMapLocationsToElastic(mapLocationsRepository::findAllByCreatedAtLessThan);
        }).whenComplete((result, error) -> {
           if (Objects.nonNull(error)) {
               log.error("Error while migrating Whole Map Locations to Elastic", error);
               failMigrationTask(task, error.getMessage());
           } else {
               completeMigrationTask(task);
           }
        });
    }

    protected void doMigrateMapLocationsToElastic(BiFunction<Instant, Pageable, Slice<MapLocations>> dataProvider) {
        Slice<MapLocations> page;
        var currentTime = Instant.now();
        Pageable pageable = PageRequest.of(0, 10, Sort.by("placeId").ascending());
        do {
            page = dataProvider.apply(currentTime, pageable);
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
            pageable = pageable.next();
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
