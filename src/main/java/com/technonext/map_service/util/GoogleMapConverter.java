package com.technonext.map_service.util;

import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.googleDtos.GoogleMapDtos;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Converter to transform Google Maps service responses to LocationMarker DTOs
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class GoogleMapConverter {

    private final AddressProcessor addressProcessor;

    /**
     * Convert Google Maps reverse geocode response to LocationMarker
     * (Remains unchanged - returns a single LocationMarker)
     */
    public LocationMarker fromReverseGeocode(GoogleMapDtos.GeocodingResponse response) {
        try {
            if (response == null || !response.isSuccess() ||
                    response.getResults() == null || response.getResults().isEmpty()) {
                return createDefaultMarker();
            }

            // Extract data from first result
            GoogleMapDtos.GeocodingResponse.GeocodingResult firstResult = response.getResults().getFirst();
            double lat = firstResult.getLatitude();
            double lng = firstResult.getLongitude();

            // Collect all addresses
            List<String> addresses = new ArrayList<>();

            // Collect all unique types for categories
            Set<String> uniqueTypes = new HashSet<>();

            // Process each result
            for (GoogleMapDtos.GeocodingResponse.GeocodingResult result : response.getResults()) {
                // Add address
                if (result.getFormattedAddress() != null && !result.getFormattedAddress().isEmpty()) {
                    addresses.add(result.getFormattedAddress());
                }

                // Add types if available
                if (result.getTypes() != null && !result.getTypes().isEmpty()) {
                    uniqueTypes.addAll(result.getTypes());
                }
            }

            // Process addresses using AddressProcessor
            String formattedAddress = addressProcessor.processAddress(addresses);

            // Filter categories (remove generic types)
            uniqueTypes.removeIf(type ->
                    type.equals("political") ||
                            type.equals("establishment") ||
                            type.equals("point_of_interest"));

            // If no categories found, add default
            if (uniqueTypes.isEmpty()) {
                uniqueTypes.add("poi");
            }

            // Join categories with commas
            String categoriesString = String.join(", ", uniqueTypes);

            return LocationMarker.builder()
                    .lat(lat)
                    .lng(lng)
                    .address(formattedAddress)
                    .category(categoriesString)
                    .source("google_maps")
                    .build();
        } catch (Exception e) {
            log.error("Error converting Google reverse geocode response: {}", e.getMessage());
            return createDefaultMarker();
        }
    }

    /**
     * Convert Google Maps geocode response to a list of LocationMarker objects
     */
    public List<LocationMarker> fromGeocode(GoogleMapDtos.GeocodingResponse response) {
        try {
            if (response == null || !response.isSuccess() ||
                    response.getResults() == null || response.getResults().isEmpty()) {
                return Collections.emptyList();
            }

            List<LocationMarker> markers = new ArrayList<>();

            // Process each result
            for (GoogleMapDtos.GeocodingResponse.GeocodingResult result : response.getResults()) {
                try {
                    // Extract coordinates
                    double lat = result.getLatitude();
                    double lng = result.getLongitude();

                    // Get address
                    String address = result.getFormattedAddress();

                    // Determine categories
                    Set<String> categories = new HashSet<>();
                    if (result.getTypes() != null && !result.getTypes().isEmpty()) {
                        categories.addAll(result.getTypes());
                    }

                    // Filter out generic categories
                    categories.removeIf(type ->
                            type.equals("political") ||
                                    type.equals("establishment") ||
                                    type.equals("point_of_interest"));

                    // If no categories found, add default
                    if (categories.isEmpty()) {
                        categories.add("poi");
                    }

                    // Join categories with commas
                    String categoriesString = String.join(", ", categories);

                    // Create marker and add to list
                    LocationMarker marker = LocationMarker.builder()
                            .lat(lat)
                            .lng(lng)
                            .address(address)
                            .category(categoriesString)
                            .source("google_maps")
                            .build();

                    markers.add(marker);
                } catch (Exception e) {
                    log.warn("Skipping invalid result in geocode response: {}", e.getMessage());
                }
            }

            return markers;
        } catch (Exception e) {
            log.error("Error converting Google geocode response to list: {}", e.getMessage());
            return Collections.emptyList();
        }
    }


    /**
     * Create a default marker when conversion fails
     */
    private LocationMarker createDefaultMarker() {
        return LocationMarker.builder()
                .lat(0)
                .lng(0)
                .address("Unknown location")
                .category("unknown")
                .source("system")
                .build();
    }
}