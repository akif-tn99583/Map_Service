package com.technonext.map_service.model.googleDtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Raw DTOs that match exactly the structure returned by Google Maps APIs
 */
public class GoogleMapApiRawDtos {

    /**
     * Matches the raw Google Geocoding API response format
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GeocodingRawResponse {
        private List<GeocodingRawResult> results;
        private String status;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class GeocodingRawResult {
            @JsonProperty("address_components")
            private List<AddressComponentRaw> addressComponents;

            @JsonProperty("formatted_address")
            private String formattedAddress;

            private Geometry geometry;

            @JsonProperty("place_id")
            private String placeId;

            private List<String> types;
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class AddressComponentRaw {
            @JsonProperty("long_name")
            private String longName;

            @JsonProperty("short_name")
            private String shortName;

            private List<String> types;
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Geometry {
            private Location location;
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Location {
            private double lat;
            private double lng;
        }
    }

    /**
     * Matches the raw Google Distance Matrix API response format
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DistanceMatrixRawResponse {
        @JsonProperty("destination_addresses")
        private List<String> destinationAddresses;

        @JsonProperty("origin_addresses")
        private List<String> originAddresses;

        private List<Row> rows;
        private String status;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Row {
            private List<Element> elements;
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Element {
            private ValueItem distance;
            private ValueItem duration;
            private String status;
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class ValueItem {
            private String text;
            private long value;
        }
    }

    /**
     * Matches the raw Google Directions API response format
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DirectionsRawResponse {
        private List<Route> routes;
        private String status;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Route {
            private List<Leg> legs;

            @JsonProperty("overview_polyline")
            private Polyline overviewPolyline;

            private String summary;
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Leg {
            private ValueItem distance;
            private ValueItem duration;

            @JsonProperty("end_address")
            private String endAddress;

            @JsonProperty("start_address")
            private String startAddress;

            private List<Step> steps;
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Step {
            private ValueItem distance;
            private ValueItem duration;

            @JsonProperty("html_instructions")
            private String htmlInstructions;

            private Polyline polyline;

            @JsonProperty("travel_mode")
            private String travelMode;

            private String maneuver;

            @JsonProperty("start_location")
            private Location startLocation;

            @JsonProperty("end_location")
            private Location endLocation;
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Polyline {
            private String points;
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Location {
            private double lat;
            private double lng;
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class ValueItem {
            private String text;
            private long value;
        }
    }

    /**
     * Matches the raw Google Places API response format
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PlacesSearchResponse {
        private List<PlaceResult> results;
        private String status;
        private String next_page_token;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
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
            @NoArgsConstructor
            @AllArgsConstructor
            @JsonIgnoreProperties(ignoreUnknown = true)
            public static class Geometry {
                private Location location;
            }

            @Data
            @NoArgsConstructor
            @AllArgsConstructor
            @JsonIgnoreProperties(ignoreUnknown = true)
            public static class Location {
                private double lat;
                private double lng;
            }

            @Data
            @NoArgsConstructor
            @AllArgsConstructor
            @JsonIgnoreProperties(ignoreUnknown = true)
            public static class OpeningHours {
                private boolean open_now;
            }
        }
    }
}
