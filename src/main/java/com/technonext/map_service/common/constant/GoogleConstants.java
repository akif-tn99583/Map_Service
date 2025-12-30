package com.technonext.map_service.common.constant;

/**
 * Constants for Google Maps API
 */
public final class GoogleConstants {

    private GoogleConstants() {
        // Utility class
    }

    // API URLs
    public static final String GEOCODE_BASE_URL = "https://maps.googleapis.com/maps/api/geocode/json";
    public static final String PLACES_TEXT_SEARCH_URL = "https://places.googleapis.com/v1/places:searchText";
    public static final String ROUTES_API_URL = "https://routes.googleapis.com/directions/v2:computeRoutes";

    // Headers
    public static final String API_KEY_HEADER = "X-Goog-Api-Key";
    public static final String FIELD_MASK_HEADER = "X-Goog-FieldMask";

    // Field masks
    public static final String PLACES_FIELD_MASK = "places.id,places.displayName,places.formattedAddress,places.location,places.types";
    public static final String ROUTES_FIELD_MASK = "routes.duration,routes.distanceMeters,routes.polyline.encodedPolyline," +
            "routes.legs.startLocation,routes.legs.endLocation,routes.legs.duration,routes.legs.staticDuration," +
            "routes.legs.steps.staticDuration,routes.legs.steps.distanceMeters,routes.legs.steps.polyline.encodedPolyline," +
            "routes.legs.steps.startLocation,routes.legs.steps.endLocation";

    public static final String ROUTES_FIELD_MULTI_LEG = "routes.legs.polyline.encodedPolyline";

    // Request parameters
    public static final String PARAM_LATLNG = "latlng";
    public static final String PARAM_LANGUAGE = "language";
    public static final String PARAM_KEY = "key";
    public static final String PARAM_TEXT_QUERY = "textQuery";
    public static final String PARAM_LANGUAGE_CODE = "languageCode";
    public static final String PARAM_MAX_RESULT_COUNT = "maxResultCount";
    public static final String PARAM_ORIGIN = "origin";
    public static final String PARAM_DESTINATION = "destination";
    public static final String PARAM_TRAVEL_MODE = "travelMode";
    public static final String PARAM_INTERMEDIATES = "intermediates";
    public static final String PARAM_UNITS = "units";
    public static final String PARAM_ROUTING_PREFERENCE = "routingPreference";
    public static final String PARAM_ROUTE_MODIFIERS = "routeModifiers";
    public static final String PARAM_LOCATION = "location";
    public static final String PARAM_LAT_LNG = "latLng";
    public static final String PARAM_LATITUDE = "latitude";
    public static final String PARAM_LONGITUDE = "longitude";
    public static final String PARAM_AVOID_TOLLS = "avoidTolls";
    public static final String PARAM_AVOID_HIGHWAYS = "avoidHighways";
    public static final String PARAM_AVOID_FERRIES = "avoidFerries";

    // JSON node names
    public static final String NODE_PLACES = "places";
    public static final String NODE_ROUTES = "routes";
    public static final String NODE_LEGS = "legs";
    public static final String NODE_STEPS = "steps";
    public static final String NODE_ID = "id";
    public static final String NODE_DISPLAY_NAME = "displayName";
    public static final String NODE_TEXT = "text";
    public static final String NODE_FORMATTED_ADDRESS = "formattedAddress";
    public static final String NODE_LOCATION = "location";
    public static final String NODE_TYPES = "types";
    public static final String NODE_DURATION = "duration";
    public static final String NODE_DISTANCE_METERS = "distanceMeters";
    public static final String NODE_POLYLINE = "polyline";
    public static final String NODE_ENCODED_POLYLINE = "encodedPolyline";
    public static final String NODE_STATIC_DURATION = "staticDuration";
    public static final String NODE_START_LOCATION = "startLocation";
    public static final String NODE_END_LOCATION = "endLocation";
    public static final String NODE_RESULTS = "results";
    public static final String NODE_STATUS = "status";
    public static final String NODE_GEOMETRY = "geometry";
    public static final String NODE_LAT = "lat";
    public static final String NODE_LNG = "lng";
    public static final String NODE_NAME = "name";
    public static final String NODE_PLACE_ID = "place_id";
    public static final String NODE_LATITUDE = "latitude";
    public static final String NODE_LONGITUDE = "longitude";
    public static final String NODE_LAT_LNG = "latLng";

    // Response status
    public static final String STATUS_OK = "OK";
    public static final String STATUS_ZERO_RESULTS = "ZERO_RESULTS";

    // Default values
    public static final String DEFAULT_LANGUAGE = "en-US";
    public static final String UNITS_METRIC = "METRIC";
    public static final String ROUTING_PREFERENCE_TRAFFIC_AWARE = "TRAFFIC_AWARE";
    public static final String DURATION_SUFFIX = "s";

    // Default messages
    public static final String UNKNOWN_LOCATION = "Unknown location";
    public static final String UNKNOWN_PLACE = "Unknown Place";
    public static final String ADDRESS_NOT_AVAILABLE = "Address not available";

    // Limits
    public static final int MIN_SEARCH_LIMIT = 1;
    public static final int MAX_SEARCH_LIMIT = 20;

    // Google place types to skip
    public static final String[] GENERIC_PLACE_TYPES = {
            "political", "establishment", "point_of_interest", "geocode"
    };

    // Region code for Bangladesh
    public static final String REGION_CODE = "BD";

    // Parameters for location biasing
    public static final String PARAM_REGION_CODE = "regionCode";
    public static final String PARAM_LOCATION_BIAS = "locationBias";
    public static final String PARAM_CIRCLE = "circle";
    public static final String PARAM_CENTER = "center";
    public static final String PARAM_RADIUS = "radius";

    // Radius presets for different area types
    public static final double NEIGHBORHOOD_RADIUS = 2000.0;    // 2km
    public static final double CITY_CENTER_RADIUS = 5000.0;     // 5km
    public static final double SMALL_CITY_RADIUS = 15000.0;     // 15km
    public static final double MEDIUM_CITY_RADIUS = 25000.0;    // 25km
    public static final double LARGE_METRO_RADIUS = 35000.0;    // 35km
    public static final double GOOGLE_MAX_LIMIT = 50000.0;    // 35km
}