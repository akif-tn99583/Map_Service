package com.technonext.map_service.service;

import com.technonext.map_service.model.dto.request.TripEventRequest;

public interface AnalyticsService {
    void recordTripEvent(TripEventRequest request);
}