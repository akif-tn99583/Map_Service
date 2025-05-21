package com.technonext.map_service.model.googleDtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class GoogleMapDtos2 {

    /**
     * Response for geocoding operations
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GeocodingResponse {
        private String status;
//        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        private List<GeocodingResult> results;

        // Custom getters for your existing API contract
        public boolean isSuccess() {
            return "OK".equals(status);
        }

        public String getMessage() {
            return status;
        }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class GeocodingResult {
            @JsonProperty("place_id")
            private String placeId;

            @JsonProperty("formatted_address")
            private String formattedAddress;

            private Geometry geometry;

            @JsonProperty("address_components")
            private List<AddressComponent> addressComponents;

            private List<String> types;

            // Custom getters to maintain compatibility
            public double getLatitude() {
                return geometry != null && geometry.location != null ?
                        geometry.location.lat : 0;
            }

            public double getLongitude() {
                return geometry != null && geometry.location != null ?
                        geometry.location.lng : 0;
            }

            @Data
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            @JsonIgnoreProperties(ignoreUnknown = true)
            public static class AddressComponent {
                @JsonProperty("long_name")
                private String longName;

                @JsonProperty("short_name")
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
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DistanceResponse {
        private String status;
        private List<Row> rows;

        // Custom getters for your existing API contract
        public boolean isSuccess() {
            return "OK".equals(status);
        }

        public String getMessage() {
            return status;
        }

        public double getDistanceInMeters() {
            if (rows != null && !rows.isEmpty() &&
                    rows.get(0).elements != null && !rows.get(0).elements.isEmpty()) {
                Element element = rows.get(0).elements.get(0);
                return element.distance != null ? element.distance.value : 0;
            }
            return 0;
        }

        public double getDurationInSeconds() {
            if (rows != null && !rows.isEmpty() &&
                    rows.get(0).elements != null && !rows.get(0).elements.isEmpty()) {
                Element element = rows.get(0).elements.get(0);
                return element.duration != null ? element.duration.value : 0;
            }
            return 0;
        }

        @Data
        @NoArgsConstructor
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Row {
            private List<Element> elements;
        }

        @Data
        @NoArgsConstructor
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Element {
            private TextValue distance;
            private TextValue duration;
        }

        @Data
        @NoArgsConstructor
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class TextValue {
            private String text;
            private int value;
        }
    }

    /**
     * Response for detailed directions
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DirectionsResponse {
        private String status;
        private List<Route> routes;

        // Custom getters for your existing API contract
        public boolean isSuccess() {
            return "OK".equals(status);
        }

        public String getMessage() {
            return status;
        }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Route {
            private String summary;

            @JsonProperty("overview_polyline")
            private Polyline overviewPolyline;

            private List<Leg> legs;

            // Custom fields that will be populated from getters
            private List<Waypoint> waypoints;

            // Custom getters to maintain compatibility
            public double getDistanceInMeters() {
                if (legs != null && !legs.isEmpty() && legs.get(0).distance != null) {
                    return legs.get(0).distance.value;
                }
                return 0;
            }

            public double getDurationInSeconds() {
                if (legs != null && !legs.isEmpty() && legs.get(0).duration != null) {
                    return legs.get(0).duration.value;
                }
                return 0;
            }

            public String getEncodedPolyline() {
                return overviewPolyline != null ? overviewPolyline.points : null;
            }

            // This will need to be populated programmatically as it's derived
            public List<Waypoint> getWaypoints() {
                return waypoints;
            }

            @Data
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            @JsonIgnoreProperties(ignoreUnknown = true)
            public static class Leg {
                private TextValue distance;
                private TextValue duration;

                @JsonProperty("start_address")
                private String startAddress;

                @JsonProperty("end_address")
                private String endAddress;

                private List<Step> steps;

                // Custom getters to maintain compatibility
                public double getDistanceInMeters() {
                    return distance != null ? distance.value : 0;
                }

                public double getDurationInSeconds() {
                    return duration != null ? duration.value : 0;
                }
            }

            @Data
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            @JsonIgnoreProperties(ignoreUnknown = true)
            public static class Step {
                private TextValue distance;
                private TextValue duration;

                @JsonProperty("html_instructions")
                private String htmlInstructions;

                private Polyline polyline;

                @JsonProperty("travel_mode")
                private String travelMode;

                private String maneuver;

                @JsonProperty("start_location")
                private LatLng startLocation;

                @JsonProperty("end_location")
                private LatLng endLocation;

                // Custom getters to maintain compatibility
                public double getDistanceInMeters() {
                    return distance != null ? distance.value : 0;
                }

                public double getDurationInSeconds() {
                    return duration != null ? duration.value : 0;
                }

                public String getInstructions() {
                    return htmlInstructions;
                }

                public String getEncodedPolyline() {
                    return polyline != null ? polyline.points : null;
                }

                public Location getStartLocation() {
                    if (startLocation == null) return null;
                    return Location.builder()
                            .latitude(startLocation.lat)
                            .longitude(startLocation.lng)
                            .build();
                }

                public Location getEndLocation() {
                    if (endLocation == null) return null;
                    return Location.builder()
                            .latitude(endLocation.lat)
                            .longitude(endLocation.lng)
                            .build();
                }
            }

            @Data
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            @JsonIgnoreProperties(ignoreUnknown = true)
            public static class Waypoint {
                private String name;
                private double latitude;
                private double longitude;
            }
        }
    }

    /**
     * Common structures used by the Google API
     */
    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Geometry {
        private LatLng location;
    }

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class LatLng {
        private double lat;
        private double lng;
    }

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Polyline {
        private String points;
    }

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TextValue {
        private String text;
        private int value;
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