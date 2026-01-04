package com.technonext.map_service.model.dto.response;

import com.technonext.map_service.model.entity.GeoCoding;
import com.technonext.map_service.model.enums.PlaceCategory;
import com.technonext.map_service.model.enums.PlaceSource;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocationMarker {
    private String placeId;
    private double lat;
    private double lng;
    private String name;
    private String address;
    private List<PlaceCategory> category;
    private PlaceSource source;

    public LocationMarker(GeoCoding geoCoding) {
        this.placeId = geoCoding.getPlaceId();
        this.lat = geoCoding.getLatitude();
        this.lng = geoCoding.getLongitude();
        this.address = geoCoding.getName();
        this.category = geoCoding.getCategory().stream()
                .map(PlaceCategory::valueOf)
                .toList();
        this.source = PlaceSource.valueOf(geoCoding.getSource());
    }
}