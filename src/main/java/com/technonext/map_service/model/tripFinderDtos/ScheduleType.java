package com.technonext.map_service.model.tripFinderDtos;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum ScheduleType {
    @JsonProperty("on_demand") ON_DEMAND,
    @JsonProperty("scheduled") SCHEDULED
}