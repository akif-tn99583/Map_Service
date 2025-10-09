package com.technonext.map_service.model.enums;

public enum TravelMode {
    DRIVE("CAR"),
    BIKE("BIKE"),
    WALK("WALKING"),
    BICYCLE("BICYCLE"),
    THREE_WHEELER("CNG");

    private final String tnMapsValue;

    TravelMode(String tnMapsValue) {
        this.tnMapsValue = tnMapsValue;
    }

    public String getTnMapsValue() {
        return tnMapsValue;
    }

    // Optional reverse lookup if ever needed
    public static TravelMode fromExternal(String tnMapsValue) {
        for (TravelMode mode : values()) {
            if (mode.tnMapsValue.equalsIgnoreCase(tnMapsValue)) {
                return mode;
            }
        }
        return null;
    }
}
