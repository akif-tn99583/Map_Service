package com.technonext.map_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.List;

@Configuration
@Profile("api")
public class OpenApiConfig {

    @Bean
    public OpenAPI mapServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("TechnoNext Map Service API")
                        .description("API for map services including geocoding, reverse geocoding, distance matrix, and more")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("TechnoNext Support")
                                .email("support@technonext.com")
                                .url("https://technonext.com/support"))
                        .license(new License()
                                .name("TechnoNext License")
                                .url("https://technonext.com/license")))
                .servers(List.of(
                        new Server().url("/").description("Default Server URL")
                ));
    }
}