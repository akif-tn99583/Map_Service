package com.technonext.map_service.model.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GoogleDirectionsResponse {
    private List<GoogleRoute> routes;
    private String status;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GoogleRoute {
        private GoogleBounds bounds;
        private String copyrights;
        private List<GoogleLeg> legs;
        private GooglePolyline overview_polyline;
        private String summary;
        private List<String> warnings;
        private List<Integer> waypoint_order;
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
    public static class GoogleLeg {
        private GoogleDistance distance;
        private GoogleDuration duration;
        private String end_address;
        private GoogleLocation end_location;
        private String start_address;
        private GoogleLocation start_location;
        private List<GoogleStep> steps;
        private List<GoogleTrafficSpeedEntry> traffic_speed_entry;
        private List<GoogleViaWaypoint> via_waypoint;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GoogleStep {
        private GoogleDistance distance;
        private GoogleDuration duration;
        private GoogleLocation end_location;
        private String html_instructions;
        private GooglePolyline polyline;
        private GoogleLocation start_location;
        private String travel_mode;
        private String maneuver;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GoogleDistance {
        private String text;
        private int value;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GoogleDuration {
        private String text;
        private int value;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GooglePolyline {
        private String points;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GoogleTrafficSpeedEntry {
        // Fields as needed
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GoogleViaWaypoint {
        // Fields as needed
    }
}
