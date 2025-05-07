package com.technonext.map_service.model.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DistanceMatrixRequest {
    private String[] origins; // Origins (e.g., driver's location)
    private String[] destinations; // Destinations (e.g., rider's locations or multiple drop-offs)
}
