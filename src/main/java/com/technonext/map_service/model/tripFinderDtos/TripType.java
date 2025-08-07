package com.technonext.map_service.model.tripFinderDtos;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum TripType {
    @JsonProperty("inner_city")
    INNER_CITY,
    
    @JsonProperty("intercity")
    INTERCITY,
    
    @JsonProperty("fixed_route")
    FIXED_ROUTE
}