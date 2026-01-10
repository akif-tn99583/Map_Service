package com.technonext.map_service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "map")
public class MapProviderConfig {

    private TnMapsConfig tnMaps = new TnMapsConfig();
    private GoogleMapsConfig googleMaps = new GoogleMapsConfig();
    private LocalDbConfig localDb = new LocalDbConfig();

    @Data
    public static class TnMapsConfig {
        private boolean reverseGeocode = true;
        private boolean geocode = true;
        private boolean directions = true;
    }

    @Data
    public static class GoogleMapsConfig {
        private boolean reverseGeocode = true;
        private boolean geocode = true;
        private boolean directions = true;
        private boolean routeSave = false;
    }

    @Data
    public static class LocalDbConfig {
        private boolean reverseGeocode = true;
        private boolean geocode = true;
        private boolean directions = false;
    }
}