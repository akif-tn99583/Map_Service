package com.technonext.map_service.model.params;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class PlaceSearchParams {

    private String term;

    private Double latitude;

    private Double longitude;

    @Builder.Default
    private String language = "en";

    @Builder.Default
    private Integer limit = 5;
}
