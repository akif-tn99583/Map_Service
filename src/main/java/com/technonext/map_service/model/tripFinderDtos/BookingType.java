package com.technonext.map_service.model.tripFinderDtos;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum BookingType {
    @JsonProperty("body_rent") BODY_RENT,
    @JsonProperty("hourly") HOURLY,
    @JsonProperty("round_trip") ROUND_TRIP,
    @JsonProperty("one_way") ONE_WAY
}
