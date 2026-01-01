package com.technonext.map_service.service;

public interface PlacePopularitySyncService {
    void syncPending();
    void syncByPlaceId(String placeId);
    void syncAll();
}
