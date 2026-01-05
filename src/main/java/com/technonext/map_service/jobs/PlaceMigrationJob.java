package com.technonext.map_service.jobs;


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

    @Scheduled(cron = "${jobs.place-migration.cron}")
    public void run() {
        log.info("Running Place Migration");
//        dataManagementService.migrateMapLocationsToElastic();
    }
}
