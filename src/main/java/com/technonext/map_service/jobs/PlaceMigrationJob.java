package com.technonext.map_service.jobs;


import com.technonext.map_service.model.enums.TaskStatus;
import com.technonext.map_service.repository.MigrationTaskRepository;
import com.technonext.map_service.service.DataManagementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("scheduler")
@RequiredArgsConstructor
public class PlaceMigrationJob {

    private final DataManagementService dataManagementService;
    private final MigrationTaskRepository migrationTaskRepository;

    @Scheduled(cron = "${jobs.place-migration.cron}")
    public void run() {
        boolean hasRunningTask = migrationTaskRepository.existsByStatus(TaskStatus.RUNNING);

        if (hasRunningTask) {
            log.info("Migration already running, skipping");
            return;
        }

        try {
            log.info("Running Place Migration");
            dataManagementService.migrateMapLocationsToElastic();
            log.info("Finished Place Migration");
        } catch (Exception e) {
            log.error("Error while running Place Migration", e);
        }
    }
}
