package com.technonext.map_service.model.tripFinderDtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class LocationDTO extends LatLng {

    @JsonProperty("place_id")
    private String placeId;

    @JsonProperty("address")
    private String address;

    @JsonProperty("category")
    private Category category;

    @JsonProperty("source")
    private Source source;

    @JsonProperty("accuracy")
    private String accuracy;

    @JsonProperty("geocode_name")
    private String geocodeName;

}
