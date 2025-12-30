package com.technonext.map_service.common.constant;

public class AppRoutes {

    private static final String API_BASE = "/api/v1";

    public static class MapsController {
        public static final String ROOT_URL = API_BASE + "/maps";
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
        public static final String SUGGESTED_LOCATIONS = "/suggested-locations";
    }

    public static class AnalyticsController {
        public static final String ROOT_URL = API_BASE + "/analytics";
        public static final String TRIP_EVENT = "/trip-event";
    }

    public static class DataManageController {
        public static final String DATA_MANAGE_URL = API_BASE + "/manage";
        private static final String MIGRATE = "migrate";
        public static final String MIGRATE_PLACES = MIGRATE +  "/places";
    }

    public static class PlaceManagementController {
        public static final String ROOT_URL = API_BASE + "/place-management";
        public static final String CREATE = ROOT_URL + "/create";
        public static final String UPDATE = ROOT_URL + "/update";
        public static final String GET_BY_PLACE_ID = ROOT_URL + "/get-by-place-id";
        public static final String GET_ALL = ROOT_URL + "/get-all";
        public static final String DELETE_BY_PLACE_ID = ROOT_URL + "/delete-by-place-id";
    }

    public static class PlacePopularitySyncController {
        public static final String ROOT_URL = API_BASE + "/place-popularity-sync";
        public static final String SYNC_PENDING = ROOT_URL + "/sync-pending";
        public static final String SYNC_BY_PLACE_ID = ROOT_URL + "/sync-by-place-id";
        public static final String SYNC_ALL = ROOT_URL + "/sync-all";
    }
}