package com.technonext.map_service.model.tripFinderDtos;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum Source {

    @JsonProperty("search") SEARCH,
    @JsonProperty("suggested") SUGGESTED,
    @JsonProperty("saved") SAVED,
    @JsonProperty("map_pin") MAP_PIN,
    @JsonProperty("gps_autofill") GPS_AUTOFILL,
    @JsonProperty("recent_history") RECENT_HISTORY,
    @JsonProperty("fallback_static") FALLBACK_STATIC

}
