package com.technonext.map_service.model.googleDtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

public class GoogleMapDtos {

    /**
     * Response for geocoding operations
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GeocodingResponse {
        private boolean success;
        private String message;
        private List<GeocodingResult> results;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class GeocodingResult {
            private String placeId;
            private String formattedAddress;
            private double latitude;
            private double longitude;
            private List<AddressComponent> addressComponents;
            private List<String> types;

            @Data
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            public static class AddressComponent {
                private String longName;
                private String shortName;
                private List<String> types;
            }
        }
    }

    /**
     * Response for distance matrix operations
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DistanceResponse {
        private boolean success;
        private String message;
        private double distanceInMeters;
        private double durationInSeconds;
    }

    /**
     * Response for detailed directions
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DirectionsResponse {
        private boolean success;
        private String message;
        private List<Route> routes;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Route {
            private double distanceInMeters;
            private double durationInSeconds;
            private String summary;
            private String encodedPolyline;
            private List<Leg> legs;
            private List<Waypoint> waypoints;

            @Data
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            public static class Leg {
                private double distanceInMeters;
                private double durationInSeconds;
                private String startAddress;
                private String endAddress;
                private List<Step> steps;
            }

            @Data
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            public static class Step {
                private double distanceInMeters;
                private double durationInSeconds;
                private String instructions;
                private String encodedPolyline;
                private String travelMode;
                private String maneuver;
                private Location startLocation;
                private Location endLocation;
            }

            @Data
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            public static class Waypoint {
                private String name;
                private double latitude;
                private double longitude;
            }
        }
    }

    /**
     * Common location class
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Location {
        private double latitude;
        private double longitude;
    }
}