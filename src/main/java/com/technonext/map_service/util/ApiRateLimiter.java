package com.technonext.map_service.util;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;

//@Component
public class ApiRateLimiter {

    private final Map<String, Semaphore> limiters = new ConcurrentHashMap<>();

    public boolean tryAcquire(String apiName, int permitsPerSecond) {
        limiters.computeIfAbsent(apiName, k -> new Semaphore(permitsPerSecond, true));
        Semaphore semaphore = limiters.get(apiName);
        boolean acquired = semaphore.tryAcquire();

        if (acquired) {
            schedulePermitRelease(semaphore);
        }
        return acquired;
    }

    private void schedulePermitRelease(Semaphore semaphore) {
        new Thread(() -> {
            try {
                Thread.sleep(1000);
                semaphore.release();
            } catch (InterruptedException ignored) {
            }
        }).start();
    }
}
