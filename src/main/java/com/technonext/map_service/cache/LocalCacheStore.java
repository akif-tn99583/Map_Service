package com.technonext.map_service.cache;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.*;

@Component
public class LocalCacheStore<T> implements CacheManager<T> {

    private final Map<String, CacheEntry<T>> cache = new ConcurrentHashMap<>();

    @Override
    public void put(String key, T value, long ttlMillis) {
        long expiryTime = System.currentTimeMillis() + ttlMillis;
        cache.put(key, new CacheEntry<>(value, expiryTime));
    }

    @Override
    public T get(String key) {
        CacheEntry<T> entry = cache.get(key);
        if (entry == null || System.currentTimeMillis() > entry.expiryTime) {
            cache.remove(key);
            return null;
        }
        return entry.value;
    }

    @Override
    public void remove(String key) {
        cache.remove(key);
    }

    @Override
    public boolean contains(String key) {
        return get(key) != null;
    }

    @Data
    @AllArgsConstructor
    private static class CacheEntry<T> {
        private T value;
        private long expiryTime;
    }
}
