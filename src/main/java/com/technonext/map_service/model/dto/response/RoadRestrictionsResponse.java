package com.technonext.map_service.model.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RoadRestrictionsResponse {
    private boolean isRestricted; // Whether the road has restrictions or not
    private String restrictionDetails; // Details about the restrictions (e.g., closures, tolls)
}
