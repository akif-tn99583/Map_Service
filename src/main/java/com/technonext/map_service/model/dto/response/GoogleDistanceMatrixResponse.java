package com.technonext.map_service.model.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GoogleDistanceMatrixResponse {
    private List<String> destination_addresses;
    private List<String> origin_addresses;
    private List<GoogleRow> rows;
    private String status;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GoogleRow {
        private List<GoogleElement> elements;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GoogleElement {
        private GoogleDistance distance;
        private GoogleDuration duration;
        private String status;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GoogleDistance {
        private String text;
        private int value; // in meters
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GoogleDuration {
        private String text;
        private int value; // in seconds
    }
}
