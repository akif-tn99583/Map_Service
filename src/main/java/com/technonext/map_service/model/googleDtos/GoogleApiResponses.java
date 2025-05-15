package com.technonext.map_service.model.googleDtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

public class GoogleApiResponses {

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PlacesSearchResponse {
        private List<PlaceResult> results;
        private String status;
        private String next_page_token;

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class PlaceResult {
            private String place_id;
            private String name;
            private String formatted_address;
            private String vicinity;
            private Geometry geometry;
            private List<String> types;
            private Float rating;
            private OpeningHours opening_hours;
            private Integer price_level;

            @Data
            @JsonIgnoreProperties(ignoreUnknown = true)
            public static class Geometry {
                private Location location;
            }

            @Data
            @JsonIgnoreProperties(ignoreUnknown = true)
            public static class Location {
                private double lat;
                private double lng;
            }

            @Data
            @JsonIgnoreProperties(ignoreUnknown = true)
            public static class OpeningHours {
                private boolean open_now;
            }
        }
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GeocodingResponse {
        private List<GeocodingResult> results;
        private String status;

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class GeocodingResult {
            private String place_id;
            private String formatted_address;
            private Geometry geometry;
            private List<AddressComponent> address_components;
            private List<String> types;

            @Data
            @JsonIgnoreProperties(ignoreUnknown = true)
            public static class Geometry {
                private Location location;
                private String location_type;
                private Viewport viewport;
            }

            @Data
            @JsonIgnoreProperties(ignoreUnknown = true)
            public static class Location {
                private double lat;
                private double lng;
            }

            @Data
            @JsonIgnoreProperties(ignoreUnknown = true)
            public static class Viewport {
                private Location northeast;
                private Location southwest;
            }

            @Data
            @JsonIgnoreProperties(ignoreUnknown = true)
            public static class AddressComponent {
                private String long_name;
                private String short_name;
                private List<String> types;
            }
        }
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DistanceMatrixResponse {
        private List<String> destination_addresses;
        private List<String> origin_addresses;
        private List<Row> rows;
        private String status;

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Row {
            private List<Element> elements;
        }

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Element {
            private Distance distance;
            private Duration duration;
            private String status;
        }

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Distance {
            private String text;
            private int value;  // in meters
        }

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Duration {
            private String text;
            private int value;  // in seconds
        }
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DirectionsResponse {
        private List<Route> routes;
        private String status;

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Route {
            private Bounds bounds;
            private String copyrights;
            private List<Leg> legs;
            private OverviewPolyline overview_polyline;
            private String summary;
            private List<String> warnings;
            private List<Integer> waypoint_order;
        }

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Bounds {
            private Location northeast;
            private Location southwest;
        }

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Location {
            private double lat;
            private double lng;
        }

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Leg {
            private Distance distance;
            private Duration duration;
            private String end_address;
            private Location end_location;
            private String start_address;
            private Location start_location;
            private List<Step> steps;
        }

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Step {
            private Distance distance;
            private Duration duration;
            private Location end_location;
            private String html_instructions;
            private OverviewPolyline polyline;
            private Location start_location;
            private String travel_mode;
            private String maneuver;
        }

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Distance {
            private String text;
            private int value;  // in meters
        }

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Duration {
            private String text;
            private int value;  // in seconds
        }

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class OverviewPolyline {
            private String points;  // encoded polyline
        }
    }
}