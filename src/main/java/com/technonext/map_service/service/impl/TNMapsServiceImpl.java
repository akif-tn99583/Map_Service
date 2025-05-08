package com.technonext.map_service.service.impl;

import com.technonext.map_service.exception.ProviderParsingException;
import com.technonext.map_service.exception.ProviderUnavailableException;
import com.technonext.map_service.model.dto.request.ReverseGeocodeRequest;
import com.technonext.map_service.model.dto.response.ReverseGeocodeResponse;
import com.technonext.map_service.service.TNMapsService;
import com.technonext.network.TNMapSDK;
import com.technonext.network.data.ApiError;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class TNMapsServiceImpl implements TNMapsService {
    private final TNMapSDK tnMapSDK;

    @Override
    public CompletableFuture<Optional<ReverseGeocodeResponse>> getReverseGeocode(ReverseGeocodeRequest request) {
        CompletableFuture<Optional<ReverseGeocodeResponse>> future = new CompletableFuture<>();

        try {
            tnMapSDK.reversegeocode(request.getLat(), request.getLon(), request.getLanguage(), new TNMapSDK.ResponseCallback<com.technonext.network.data.model.reversGeocode.ReverseGeocodeResponse>() {
                @Override
                public void onSuccess(com.technonext.network.data.model.reversGeocode.ReverseGeocodeResponse sdkResponse) {
                    try {
                        var data = sdkResponse.getData();
                        if (data == null || data.getAddress() == null) {
                            future.complete(Optional.empty());
                            return;
                        }

                        var address = data.getAddress();

                        ReverseGeocodeResponse response = ReverseGeocodeResponse.builder()
                                .formattedAddress(data.getDisplayName())
                                .street(address.getRoad())
                                .city(address.getCity())
                                .state(address.getState())
                                .country(address.getCountry())
                                .postalCode(address.getPostcode())
                                .build();

                        future.complete(Optional.of(response));
                    } catch (Exception e) {
                        log.error("Mapping error in getReverseGeocode: {}", e.getMessage(), e);
                        future.complete(Optional.empty());
                    }
                }

                @Override
                public void onError(ApiError error) {
                    log.warn("SDK error during reverse geocode: {}", error.getMessage());
                    future.complete(Optional.empty());
                }
            });
        } catch (Exception e) {
            log.error("Exception while calling reverse geocode: {}", e.getMessage(), e);
            future.complete(Optional.empty());
        }

        return future;
    }

}
