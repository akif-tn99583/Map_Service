package com.technonext.map_service.model.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RoadRestrictionsRequest {
    private String areaCode; // Area code to identify the region for road restrictions
}
