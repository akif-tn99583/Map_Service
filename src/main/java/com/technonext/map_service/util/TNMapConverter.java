package com.technonext.map_service.util;

import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.network.data.model.geocode.GeocodeResponse;
import com.technonext.network.data.model.geocode.GeocodeData;
import com.technonext.network.data.model.reversGeocode.Address;
import com.technonext.network.data.model.reversGeocode.ReverseGeocodeResponse;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Converter to transform TN Map service responses to LocationMarker DTOs
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class TNMapConverter {

    private final AddressProcessor addressProcessor;

    /**
     * Convert TN Map reverse geocode response to LocationMarker
     */
    public LocationMarker fromReverseGeocode(ReverseGeocodeResponse response) {
        try {
            if (response == null || !response.getStatus() || response.getData() == null) {
                return createDefaultMarker();
            }

            // Extract coordinates from response (stored as strings)
            double lat = Double.parseDouble(response.getData().getLat());
            double lng = Double.parseDouble(response.getData().getLon());

            // Collect all address components for processing
            List<String> addressParts = new ArrayList<>();

            // Add primary identifiers
            if (response.getData().getDisplayName() != null) {
                addressParts.add(response.getData().getDisplayName());
            }

            if (response.getData().getName() != null) {
                addressParts.add(response.getData().getName());
            }

            // Add address components if available
            if (response.getData().getAddress() != null) {
                Address addr = response.getData().getAddress();

                // Add all address fields if they exist
                addIfNotNull(addressParts, addr.getRoad());
                addIfNotNull(addressParts, addr.getSuburb());
                addIfNotNull(addressParts, addr.getBorough());
                addIfNotNull(addressParts, addr.getCity());
                addIfNotNull(addressParts, addr.getStateDistrict());
                addIfNotNull(addressParts, addr.getState());
                addIfNotNull(addressParts, addr.getMunicipality());
                addIfNotNull(addressParts, addr.getPostcode());

                // Build country with code if available
                if (addr.getCountry() != null) {
                    String countryText = addr.getCountry();
                    if (addr.getCountryCode() != null) {
                        countryText += " (" + addr.getCountryCode() + ")";
                    }
                    addressParts.add(countryText);
                }
            }

            // Process address components using AddressProcessor
            String formattedAddress;
            if (!addressParts.isEmpty()) {
                formattedAddress = addressProcessor.processAddress(addressParts);
            } else {
                formattedAddress = "Location at " + lat + ", " + lng;
            }

            // Get category from response or use default
            String category = "poi";
            if (response.getData().getCategory() != null && !response.getData().getCategory().isEmpty()) {
                category = response.getData().getCategory();
            } else if (response.getData().getType() != null && !response.getData().getType().isEmpty()) {
                category = response.getData().getType();
            } else if (response.getData().getAddresstype() != null && !response.getData().getAddresstype().isEmpty()) {
                category = response.getData().getAddresstype();
            }

            return LocationMarker.builder()
                    .lat(lat)
                    .lng(lng)
                    .address(formattedAddress)
                    .category(category)
                    .source("map_pin")
                    .build();
        } catch (Exception e) {
            log.error("Error converting TN reverse geocode response: {}", e.getMessage());
            return createDefaultMarker();
        }
    }

    /**
     * Helper method to add non-null, non-empty strings to a list
     */
    private void addIfNotNull(List<String> list, String value) {
        if (value != null && !value.isEmpty()) {
            list.add(value);
        }
    }

    /**
     * Convert TN Map geocode response to a list of LocationMarker objects
     */
    public List<LocationMarker> fromGeocode(GeocodeResponse response) {
        try {
            if (response == null || !response.isStatus() ||
                    response.getData() == null || response.getData().isEmpty()) {
                return Collections.emptyList();
            }

            List<LocationMarker> markers = new ArrayList<>();

            // Process each result
            for (GeocodeData result : response.getData()) {
                try {
                    // Extract coordinates
                    double lat = Double.parseDouble(result.getLat());
                    double lng = Double.parseDouble(result.getLon());

                    // Collect all address components for processing
                    List<String> addressParts = new ArrayList<>();

                    // Add primary identifiers
                    addIfNotNull(addressParts, result.getDisplayName());
                    addIfNotNull(addressParts, result.getName());

                    // Process address components using AddressProcessor
                    String formattedAddress;
                    if (!addressParts.isEmpty()) {
                        formattedAddress = addressProcessor.processAddress(addressParts);
                    } else {
                        formattedAddress = "Location at " + lat + ", " + lng;
                    }

                    // Determine category
                    String category = "poi";
                    if (result.getName() != null && !result.getName().isEmpty()) {
                        category = result.getName();
                    }

                    // Create marker and add to list
                    LocationMarker marker = LocationMarker.builder()
                            .lat(lat)
                            .lng(lng)
                            .address(formattedAddress)
                            .category(category)
                            .source("map_pin")
                            .build();

                    markers.add(marker);
                } catch (Exception e) {
                    log.warn("Skipping invalid result in geocode response: {}", e.getMessage());
                }
            }

            return markers;
        } catch (Exception e) {
            log.error("Error converting TN geocode response to list: {}", e.getMessage());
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