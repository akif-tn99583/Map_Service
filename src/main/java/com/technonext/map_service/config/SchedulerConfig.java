package com.technonext.map_service.config;

import com.technonext.map_service.service.DataManagementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.Executors;


@Profile("scheduler")
@Configuration
@EnableScheduling
@Slf4j
@RequiredArgsConstructor
public class SchedulerConfig implements SchedulingConfigurer {
    private final DataManagementService dataManagementService;

    @Override
    public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {
        taskRegistrar.setScheduler(
                Executors.newSingleThreadScheduledExecutor(Thread.ofVirtual().name("scheduler-", 0)
                        .factory()
                ));
        taskRegistrar.addFixedDelayTask(
                () -> {
                    log.info("Running Place Migration");
                    dataManagementService.migrateMapLocationsToElastic();
                },
                Duration.of(1, ChronoUnit.HOURS)
        );
    }
}
