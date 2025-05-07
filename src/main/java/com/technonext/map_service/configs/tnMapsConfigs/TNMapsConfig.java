package com.technonext.map_service.configs.tnMapsConfigs;

import com.technonext.network.TNMapSDK;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TNMapsConfig {

    @Value("${tn-maps.api-key}")
    private String apiKey;

    @Value("${tn-maps.package-name}")
    private String packageName;

    @Bean
    public TNMapSDK tnMapSDK() {
        return TNMapSDK.getInstance(apiKey,packageName);
    }
}
