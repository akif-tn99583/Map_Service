package com.technonext.map_service.service.impl;

import com.technonext.map_service.model.dto.request.TripEventRequest;
import com.technonext.map_service.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    @Override
    public void recordTripEvent(TripEventRequest request) {

        // Generate unique event ID
        String eventId = UUID.randomUUID().toString();

        // Log the trip event for now
        log.info("Recording trip event - ID: {}, Pickup: [{}, {}], Dropoff: [{}, {}]",
                eventId,
                request.getPickup().getLatitude(),
                request.getPickup().getLongitude(),
                request.getDropoff().getLatitude(),
                request.getDropoff().getLongitude());

        // TODO: Future enhancements
        // - Store event in database
        // - Update surge calculations
        // - Send to analytics pipeline

        log.debug("Trip event {} processed successfully", eventId);

    }
}