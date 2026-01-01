package com.technonext.map_service.service;

import com.technonext.map_service.model.common.PaginatedResponse;
import com.technonext.map_service.model.dto.request.PlaceCreateRequest;
import com.technonext.map_service.model.dto.request.PlaceUpdateRequest;
import com.technonext.map_service.model.dto.response.PlaceResponse;
import org.springframework.data.domain.Pageable;

public interface PlacePopularityService {

    PlaceResponse create(PlaceCreateRequest request);
    PlaceResponse update(String placeId, PlaceUpdateRequest request);
    PlaceResponse getByPlaceId(String placeId);
    PaginatedResponse<PlaceResponse> getAll(Pageable pageable, String query);
    void deleteByPlaceId(String placeId);
}
