package com.technonext.map_service.model.tripFinderDtos;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum PassengerType {
    @JsonProperty("self") SELF,
    @JsonProperty("other") OTHER
}