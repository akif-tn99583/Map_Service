package com.technonext.map_service.model.tripFinderDtos;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum ServiceCategory {
    @JsonProperty("ride") RIDE,
    @JsonProperty("delivery") DELIVERY
}