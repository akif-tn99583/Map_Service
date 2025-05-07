package com.technonext.map_service.model.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class PlaceSearchResponse {
    private List<String> places; // List of places found based on the search query
}
