package com.technonext.map_service.util;

import com.technonext.map_service.model.dto.response.LocationMarker;

import java.math.BigDecimal;

public class GeoUtils {

    private static final double EARTH_RADIUS_KM = 6371;

    public static double haversine(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        lat1 = Math.toRadians(lat1);
        lat2 = Math.toRadians(lat2);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }

    public static double toRadians(double degrees) {
        return Math.toRadians(degrees);
    }

    public static BigDecimal convertToSixDecimalPlaces(double value) {
        String valueAsString = String.format("%.6f", value);
        return new BigDecimal(valueAsString);
    }

    public static String generateNormalizedLatLong(LocationMarker marker) {
        return convertToSixDecimalPlaces(marker.getLat()).toPlainString() + "_" +
                convertToSixDecimalPlaces(marker.getLng()).toPlainString();
    }
}
