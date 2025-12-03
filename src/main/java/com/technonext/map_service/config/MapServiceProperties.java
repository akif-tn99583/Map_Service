package com.technonext.map_service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "map-service")
@Data
public class MapServiceProperties {

    private Providers providers = new Providers();
    private int overallTimeoutMs = 10000; // 10 seconds default overall timeout

    @Data
    public static class Providers {
        private ProviderConfig tnMaps = new ProviderConfig(700, 2, true);
        private ProviderConfig googleMaps = new ProviderConfig(1500, 1, true);
    }

    @Data
    public static class ProviderConfig {
        private int timeoutMs;
        private int maxRetries;
        private boolean enabled;

        public ProviderConfig() {
        }

        public ProviderConfig(int timeoutMs, int maxRetries, boolean enabled) {
            this.timeoutMs = timeoutMs;
            this.maxRetries = maxRetries;
            this.enabled = enabled;
        }
    }
}