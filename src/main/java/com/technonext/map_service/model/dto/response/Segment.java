package com.technonext.map_service.model.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class Segment {
    private Integer waypointOrder;
    private Double distance;        // Distance of this segment in meters
    private Double duration;        // Duration of this segment in seconds
    private String polyline;        // Polyline for this segment
    private LatLng startLocation;   // Where this segment starts
    private LatLng endLocation;     // Where this segment ends
}
