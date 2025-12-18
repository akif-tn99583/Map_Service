package com.technonext.map_service.service;

public interface DataManagementService {
    void migrateMapLocationsToElastic();

    void migrateWholeMapLocationsToElastic();
}
