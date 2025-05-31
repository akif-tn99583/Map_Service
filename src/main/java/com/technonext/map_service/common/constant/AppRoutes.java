package com.technonext.map_service.common.constant;

public class AppRoutes {

    public static class MapsController {
        public static final String ROOT_URL = "/mapsapi/api/v1/maps";
        public static final String PLACES_SEARCH = "/places/search";
        public static final String DIRECTIONS = "/directions";
        public static final String GEOCODE = "/reverse";
        public static final String REVERSE_GEOCODE = "/reverse-geocode";
        public static final String DISTANCE_MATRIX = "/distance-matrix";
        public static final String DISTANCE_MATRIX_DETAILS = DISTANCE_MATRIX + "/details";
        public static final String TRAFFIC_DATA = "/traffic-data";
        public static final String ROAD_RESTRICTIONS = "/road-restrictions";
        public static final String ROUTE_OPTIMIZATION = "/route-optimization";
        public static final String GEO_FENCE = "/geo-fence";
        public static final String ROUTE_PROFILE = "/route-profile";
    }

    // Add this to your existing AppRoutes.java class
    public static class AnalyticsController {
        public static final String BASE_PATH = "/analytics";
        public static final String TRIP_EVENT = "/trip-event";
    }
}