package com.technonext.map_service.service;

import com.technonext.map_service.model.dto.response.RouteResponseV2;

public interface RouteDataService {
    void saveRouteData(RouteResponseV2 routeResponse);
}
