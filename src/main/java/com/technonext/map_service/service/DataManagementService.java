package com.technonext.map_service.service;

public interface DataManagementService {
    void migrateMapLocationsToElasticAsync();

    void migrateMapLocationsToElastic();

    void migrateWholeMapLocationsToElastic();
}
