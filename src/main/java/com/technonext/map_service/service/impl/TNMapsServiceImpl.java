package com.technonext.map_service.service.impl;

import com.technonext.map_service.model.dto.request.ReverseGeocodeRequest;
import com.technonext.map_service.model.dto.response.ReverseGeocodeResponse;
import com.technonext.map_service.service.TNMapsService;
import com.technonext.network.TNMapSDK;
import com.technonext.network.data.ApiError;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@Slf4j
@Service
@RequiredArgsConstructor
public class TNMapsServiceImpl implements TNMapsService {
    private final TNMapSDK tnMapSDK;

    @Override
    public CompletableFuture<ReverseGeocodeResponse> getReverseGeocode(ReverseGeocodeRequest request) {

        CompletableFuture<ReverseGeocodeResponse> future = new CompletableFuture<>();

        tnMapSDK.reversegeocode(request.getLat(), request.getLon(), request.getLanguage(), new TNMapSDK.ResponseCallback<com.technonext.network.data.model.reversGeocode.ReverseGeocodeResponse>() {
            @Override
            public void onSuccess(com.technonext.network.data.model.reversGeocode.ReverseGeocodeResponse sdkResponse) {
                // Mapping logic
                com.technonext.network.data.model.reversGeocode.Data data = sdkResponse.getData();
                com.technonext.network.data.model.reversGeocode.Address sdkAddress = data.getAddress();

                ReverseGeocodeResponse response = ReverseGeocodeResponse.builder()
                        .formattedAddress(data.getDisplayName())
                        .street(sdkAddress.getRoad())
                        .city(sdkAddress.getCity())
                        .state(sdkAddress.getState())
                        .country(sdkAddress.getCountry())
                        .postalCode(sdkAddress.getPostcode())
                        .build();

                future.complete(response);
            }

            @Override
            public void onError(ApiError error) {
                future.completeExceptionally(new RuntimeException("SDK Error: " + error.getMessage()));
            }
        });

        try {
            return future.get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Reverse geocoding failed: " + e.getMessage(), e);
        }
    }
}
