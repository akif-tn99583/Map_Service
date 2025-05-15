package com.technonext.map_service.service;

import com.technonext.map_service.model.dto.response.PlaceSearchResponse;
import com.technonext.map_service.model.googleDtos.GoogleMapDtos;

import java.util.concurrent.CompletableFuture;

/**
 * Google Maps service for geocoding, reverse geocoding, routing, and place search.
 */
public interface GoogleMapService {

    /**
     * Perform geocoding using a text address/query.
     *
     * @param query    Address or place name
     * @param language Language code (e.g. "en")
     * @param limit    Max number of results
     * @return CompletableFuture with GeocodingResponse
     */
    CompletableFuture<GoogleMapDtos.GeocodingResponse> geocode(String query, String language, int limit);

    /**
     * Perform reverse geocoding using latitude and longitude.
     *
     * @param lat      Latitude
     * @param lon      Longitude
     * @param language Language code (e.g. "en")
     * @return CompletableFuture with GeocodingResponse
     */
    CompletableFuture<GoogleMapDtos.GeocodingResponse> reverseGeocode(double lat, double lon, String language);

    /**
     * Get simple distance and duration between two points.
     *
     * @param fromLat Latitude of origin
     * @param fromLon Longitude of origin
     * @param toLat   Latitude of destination
     * @param toLon   Longitude of destination
     * @param mode    Travel mode (driving, walking, bicycling, transit)
     * @return CompletableFuture with DistanceResponse
     */
    CompletableFuture<GoogleMapDtos.DistanceResponse> getDistanceMatrix(
            double fromLat, double fromLon, double toLat, double toLon, String mode
    );

    /**
     * Get detailed directions between two points.
     *
     * @param fromLat Latitude of origin
     * @param fromLon Longitude of origin
     * @param toLat   Latitude of destination
     * @param toLon   Longitude of destination
     * @param mode    Travel mode (driving, walking, bicycling, transit)
     * @return CompletableFuture with DirectionsResponse
     */
    CompletableFuture<GoogleMapDtos.DirectionsResponse> getDistanceMatrixDetails(
            double fromLat, double fromLon, double toLat, double toLon, String mode
    );

    /**
     * Search for places using text query.
     *
     * @param query    Search query text
     * @param language Language code (e.g. "en")
     * @param limit    Maximum results to return
     * @return CompletableFuture with PlaceSearchResponse
     */
    CompletableFuture<PlaceSearchResponse> searchPlaces(String query, String language, int limit);

    /**
     * Search for places near a location.
     *
     * @param query    Search query text
     * @param lat      Latitude to search near
     * @param lon      Longitude to search near
     * @param radius   Search radius in meters
     * @param language Language code (e.g. "en")
     * @param limit    Maximum results to return
     * @return CompletableFuture with PlaceSearchResponse
     */
    CompletableFuture<PlaceSearchResponse> searchPlacesNearby(
            String query, double lat, double lon, int radius, String language, int limit);
}
