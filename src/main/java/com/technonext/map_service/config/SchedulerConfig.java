package com.technonext.map_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;


@Profile("scheduler")
@Configuration
@EnableScheduling
public class SchedulerConfig  {

    @Value(value = "${jobs.scheduler.await-termination:#{60}}")
    private Integer awaitTerminationSeconds;

    @Value(value = "${jobs.scheduler.pool-size:#{10}}")
    private Integer poolSize;

    @Bean(name = "schedulerTaskExecutor")
    public TaskScheduler schedulerTaskExecutor() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(poolSize);
        scheduler.setThreadNamePrefix("scheduler-");
        scheduler.setAwaitTerminationSeconds(awaitTerminationSeconds);
        scheduler.setWaitForTasksToCompleteOnShutdown(true);
        scheduler.setVirtualThreads(true);
        scheduler.initialize();
        return scheduler;
    }
}
