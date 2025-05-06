package com.technonext.map_service.cache;

public interface CacheManager<T> {
    void put(String key, T value, long ttlMillis);
    T get(String key);
    void remove(String key);
    boolean contains(String key);
}
