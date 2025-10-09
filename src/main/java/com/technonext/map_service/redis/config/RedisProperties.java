package com.technonext.map_service.redis.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConfigurationProperties(prefix = "spring.data.redis")
@Getter
@Setter
public class RedisProperties {


    private String password;
    private Cluster cluster;

    @Setter
    @Getter
    public static class Cluster {
        private List<String> nodes;
    }
}
