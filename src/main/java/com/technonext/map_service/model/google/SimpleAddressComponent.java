package com.technonext.map_service.model.google;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class SimpleAddressComponent {
    @JsonProperty("long_name")
    public String longName;

    @JsonProperty("short_name")
    public String shortName;

    @JsonProperty("types")
    public List<String> rawTypes;
}
