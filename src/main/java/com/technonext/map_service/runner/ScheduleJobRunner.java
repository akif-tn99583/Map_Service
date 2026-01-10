package com.technonext.map_service.runner;

import com.technonext.map_service.service.DataManagementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Profile("job")
@Component
@RequiredArgsConstructor
public class ScheduleJobRunner implements ApplicationRunner {

    private final DataManagementService dataManagementService;
    private final ConfigurableApplicationContext context;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        int exitCode = 0;
        try {
            log.info("Starting place migration Job");
            dataManagementService.migrateMapLocationsToElastic();
            log.info("Completed place migration Job");
        } catch (Exception e) {
            log.error("Error occurred while running place migration", e);
            exitCode = 1;
        } finally {
            log.info("Shutting down application with exit code: {}", exitCode);
            int finalExitCode = exitCode;
            SpringApplication.exit(context, () -> finalExitCode);
        }
    }
}
