package com.technonext.map_service.model.dto.response;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class RouteDto {
    private Double distance;        // Total distance in meters
    private Double duration;        // Total duration in seconds
    private String polyline;        // Encoded polyline for entire route
    private List<Segment> segments; // Individual segments/steps
}
