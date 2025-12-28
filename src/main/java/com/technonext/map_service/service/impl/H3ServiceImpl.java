package com.technonext.map_service.service.impl;

import com.technonext.map_service.service.H3Service;
import com.uber.h3core.H3Core;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class H3ServiceImpl implements H3Service {

    private final H3Core h3;

    public H3ServiceImpl() throws IOException {
        this.h3 = H3Core.newInstance();
    }

    @Override
    public String getCellIndexFromLatLon(double lat, double lon) {
        return getCellIndexFromLatLon(lat, lon, 13);
    }

    @Override
    public String getCellIndexFromLatLon(double lat, double lon, int resolution) {
        return h3.latLngToCellAddress(lat, lon, resolution);
    }
}
