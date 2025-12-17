package com.technonext.map_service.kafka.data;

import com.technonext.map_service.model.enums.PlaceCategory;
import com.technonext.map_service.model.enums.PlaceSource;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class PlaceData {
    private String placeId;
    private String name;
    private String address;
    private String suggest;
    @Builder.Default
    private String language = "en";
    private List<PlaceCategory> categories;
    private PlaceSource source;
    private double latitude;
    private double longitude;
    private Integer popularity;
    private String h3CellIndexRes13;
}
