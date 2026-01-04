package com.technonext.map_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.ArrayList;
import java.util.Arrays;

@SpringBootApplication
public class MapServiceApplication {

    public static void main(String[] args) {
        SpringApplication app  = new SpringApplication(MapServiceApplication.class);

        if (Arrays.asList(args).contains("-s")) {
            app.setAdditionalProfiles("scheduler");
        }

        app.run(args);
    }

}
