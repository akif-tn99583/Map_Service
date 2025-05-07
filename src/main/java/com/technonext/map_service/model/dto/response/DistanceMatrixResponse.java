package com.technonext.map_service.model.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DistanceMatrixResponse {
    private String[][] distanceMatrix; // Matrix of distances between multiple locations
    private String[][] timeMatrix; // Matrix of travel times between locations
}
