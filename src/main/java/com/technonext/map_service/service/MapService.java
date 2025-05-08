package com.technonext.map_service.service;

import com.technonext.map_service.model.dto.request.*;
import com.technonext.map_service.model.dto.response.*;

import java.util.concurrent.ExecutionException;

public interface MapService {

    PlaceSearchResponse searchPlace(PlaceSearchRequest request);

    DirectionsResponse getDirections(DirectionsRequest request);

    ReverseGeocodeResponse reverseGeocode(ReverseGeocodeRequest request) throws ExecutionException, InterruptedException;

    DistanceMatrixResponse getDistanceMatrix(DistanceMatrixRequest request);

    TrafficDataResponse getTrafficData(TrafficDataRequest request);

    RoadRestrictionsResponse getRoadRestrictions(RoadRestrictionsRequest request);

    RouteOptimizationResponse optimizeRoute(RouteOptimizationRequest request);

    GeoFenceResponse getGeoFence(GeoFenceRequest request);

    GeoFenceResponse updateGeoFence(GeoFenceUpdateRequest request);

    RouteProfileResponse getRouteProfile(RouteProfileRequest request);
}
