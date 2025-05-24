package com.technonext.map_service.model.dto.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RouteDto {
    private Double distance;        // Total distance in meters
    private Double duration;        // Total duration in seconds
    private String polyline;        // Encoded polyline for entire route
    private List<Segment> segments; // Individual segments/steps
}
