package com.technonext.map_service.model.dto.response;

import com.technonext.map_service.model.enums.PlaceCategory;
import com.technonext.map_service.model.enums.PlaceSource;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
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
}