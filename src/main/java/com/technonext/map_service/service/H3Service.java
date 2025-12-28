package com.technonext.map_service.service;

public interface H3Service {
    String getCellIndexFromLatLon(double lat, double lon);

    String getCellIndexFromLatLon(double lat, double lon, int resolution);
}
