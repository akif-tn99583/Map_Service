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
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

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
        var currentTime = Instant.now();
        Pageable pageable = PageRequest.of(0, 10, Sort.by("placeId").ascending());
        var lastCompletedTask = migrationTaskRepository.findTopByTypeAndStatusOrderByIdDesc(MigrationType.PLACES, TaskStatus.COMPLETED);
        var task = createMigrationTask(MigrationType.PLACES);

        Slice<MapLocations> page;
        do {
            page = lastCompletedTask.isPresent()
                    ? mapLocationsRepository.findAllByCreatedAtBetween(lastCompletedTask.get().getCompletedAt(), currentTime, pageable)
                    : mapLocationsRepository.findAllByCreatedAtLessThan(currentTime, pageable);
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

        completeMigrationTask(task);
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
}
