package com.technonext.map_service.model.enums;

public enum PlaceSource {
    SEARCH,           // User typed in search
    SUGGESTED,        // AI/ML or popularity-based suggestions
    SAVED,            // From saved locations
    MAP_PIN,          // User tapped on map
    GPS_AUTOFILL,     // Auto-detected using GPS
    RECENT_HISTORY,   // Past used location
    FALLBACK_STATIC,  // Fallback if location detection fails
    GEOCODING         // Keep existing geocoding source
}