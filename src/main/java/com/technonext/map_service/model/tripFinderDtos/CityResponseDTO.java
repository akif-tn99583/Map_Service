package com.technonext.map_service.model.tripFinderDtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CityResponseDTO {
    @JsonProperty("pickup_city")
    private CityInfo pickupCity;
    @JsonProperty("drop_city")
    private CityInfo dropCity;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class CityInfo {
        private String name;
        private String code;
    }
}