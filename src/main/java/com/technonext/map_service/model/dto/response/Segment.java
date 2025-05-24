package com.technonext.map_service.model.dto.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Segment {
    private Double distance;        // Distance of this segment in meters
    private Double duration;        // Duration of this segment in seconds
    private String polyline;        // Polyline for this segment
//    private LatLng startLocation;   // Where this segment starts //Todo: need to find what TnMaps provides for this
//    private LatLng endLocation;     // Where this segment ends //Todo: need to find what TnMaps provides for this
}
