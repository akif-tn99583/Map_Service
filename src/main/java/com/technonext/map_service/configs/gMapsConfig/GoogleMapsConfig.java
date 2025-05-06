//package com.technonext.map_service.configs.gMapsConfig;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.web.client.RestTemplate;
//
//@Configuration
//public class GoogleMapsConfig {
//
//    @Value("${google.maps.api.key}")
//    private String googleMapsApiKey;
//
//    @Value("${google.maps.api.url}")
//    private String googleMapsApiUrl;
//
//    @Bean
//    public RestTemplate restTemplate() {
//        return new RestTemplate();
//    }
//
//    @Bean
//    public String googleMapsApiKey() {
//        return googleMapsApiKey;
//    }
//
//    @Bean
//    public String googleMapsApiUrl() {
//        return googleMapsApiUrl;
//    }
//}
