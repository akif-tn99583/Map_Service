package com.technonext.map_service.redis.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class RedisService {
    private static final String redisErrorMessagePrefix = "Error fetching data in Redis cache: {} for key : ";
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    public void set(String key, Object value) {
        try {
            String json = objectMapper.writeValueAsString(value);  // Convert list to JSON
            redisTemplate.opsForValue().set(key, json);
        } catch (Exception e) {
            log.error("Error storing data in Redis cache: {} for key : {}", e.getMessage(), key);
        }
    }


    public Object get(String key) {
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.error(redisErrorMessagePrefix+key, e.getMessage());
            return null;
        }
    }

    public Boolean hasKey(String key) {
        try{
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        }catch (Exception e){
            log.error(redisErrorMessagePrefix+key, e.getMessage());
            return false;
        }
    }

    public <T> T get(String key, Class<T> type) {
        try {
            String value = (String) redisTemplate.opsForValue().get(key);
            if (value != null) {
                return objectMapper.readValue(value, type);
            }
            return null;
        } catch (Exception e) {
            log.error(redisErrorMessagePrefix+key, e.getMessage());
            return null;
        }
    }

    public <T> List<T> getList(String key, Class<T> clazz) {
        try {
            String json = Objects.requireNonNull(redisTemplate.opsForValue().get(key)).toString();
            if (json != null) {
                return objectMapper.readValue(json,
                        objectMapper.getTypeFactory().constructCollectionType(List.class, clazz));
            }
        } catch (Exception e) {
            log.error(redisErrorMessagePrefix+key, e.getMessage());
        }
        return Collections.emptyList();
    }

    public void delete(String key) {
        try {
            redisTemplate.delete(key);
        } catch (Exception e) {
            log.error("Error deleting data from Redis cache: {}", e.getMessage());
        }
    }

    public void deleteKeysByPattern(String pattern) {
        Set<String> keys = redisTemplate.keys(pattern + "*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    public void delete(Set<String> keys) {
        try {
            redisTemplate.delete(keys);
        } catch (Exception e) {
            log.error("Error deleting batch data from Redis cache: {} ", e.getMessage());
        }
    }

    public void setWithExpiry(String key, Object value, Duration timeout) {
        try {
            String json = objectMapper.writeValueAsString(value);
            redisTemplate.opsForValue().set(key, json, timeout);
        } catch (Exception e) {
            log.error("Error storing data with expiry in Redis cache: {} for key : "+key, e.getMessage());
        }
    }

    public Set<String> getKeysByPattern(String pattern) {
        try {
            return redisTemplate.keys(pattern);
        } catch (Exception e) {
            log.error("Error storing fetching set of data from Redis cache: {} for key pattern: "+pattern, e.getMessage());
            return Collections.emptySet();
        }
    }
}
