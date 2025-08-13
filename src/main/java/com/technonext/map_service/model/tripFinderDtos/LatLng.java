package com.technonext.map_service.model.tripFinderDtos;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class LatLng {

    @Schema(description = "Latitude", example = "23.780573")
    @JsonProperty("latitude")
    private double lat;

    @Schema(description = "Longitude", example = "90.279239")
    @JsonProperty("longitude")
    private double lng;

}
