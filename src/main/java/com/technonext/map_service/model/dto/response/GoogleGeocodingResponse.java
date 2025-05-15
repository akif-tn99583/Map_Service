package com.technonext.map_service.model.dto.response;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GoogleGeocodingResponse {
    private List<GoogleGeocodingResult> results;
    private String status;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GoogleGeocodingResult {
        private String place_id;
        private String formatted_address;
        private GoogleGeometry geometry;
        private List<GoogleAddressComponent> address_components;
        private List<String> types;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GoogleGeometry {
        private GoogleLocation location;
        private String location_type;
        private GoogleBounds bounds;
        private GoogleBounds viewport;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GoogleBounds {
        private GoogleLocation northeast;
        private GoogleLocation southwest;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GoogleLocation {
        private double lat;
        private double lng;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GoogleAddressComponent {
        private String long_name;
        private String short_name;
        private List<String> types;
    }
}
