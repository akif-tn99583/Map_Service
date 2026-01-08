package com.technonext.map_service.service.impl;

import com.technonext.map_service.common.constant.GoogleConstants;
import com.technonext.map_service.config.MapProviderConfig;
import com.technonext.map_service.exception.ServiceException;
import com.technonext.map_service.model.dto.request.DirectionsRequest;
import com.technonext.map_service.model.dto.request.PlaceSearchRequest;
import com.technonext.map_service.model.dto.request.ReverseGeocodeRequest;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.dto.response.RouteResponseDto;
import com.technonext.map_service.model.dto.response.RouteResponseV2;
import com.technonext.map_service.model.enums.TravelMode;
import com.technonext.map_service.model.google.SimpleGeocodingResponse;
import com.technonext.map_service.service.GoogleMapService;
import com.technonext.map_service.service.RouteDataService;
import com.technonext.map_service.util.GoogleMapConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

@Service
@Slf4j
@RequiredArgsConstructor
public class GoogleMapServiceImpl implements GoogleMapService {

    private final WebClient webClient;
    private final GoogleMapConverter googleMapConverter;
    private final MapProviderConfig config;
    private final RouteDataService routeDataService;

    @Value("${google.maps.api-key}")
    private String apiKey;

    @Override
    public CompletableFuture<List<LocationMarker>> geocode(PlaceSearchRequest request) {
        if (!config.getGoogleMaps().isGeocode()) {
            log.info("Google Maps is disabled for geocode");
            return CompletableFuture.failedFuture(new ServiceException("Google Maps disabled"));
        }

        return callGoogleMaps(client -> client.post()
                .uri(GoogleConstants.PLACES_TEXT_SEARCH_URL)
                .header("Content-Type", "application/json")
                .header(GoogleConstants.API_KEY_HEADER, apiKey)
                .header(GoogleConstants.FIELD_MASK_HEADER, GoogleConstants.PLACES_FIELD_MASK)
                .bodyValue(googleMapConverter.buildPlaceSearchRequest(request))
                .retrieve()
                .bodyToMono(String.class)
                .map(response -> googleMapConverter.parseNewPlacesApiToLocationMarkers(response, request.getLimit()))
                .doOnSuccess(list -> log.info("Places Text Search successful: {} results", list.size()))
                .doOnError(err -> log.error("Places Text Search failed for query: {}", request.getQuery(), err)));
    }

    @Override
    public CompletableFuture<LocationMarker> reverseGeocode(ReverseGeocodeRequest request) {
        if (!config.getGoogleMaps().isReverseGeocode()) {
            log.info("Google Maps is disabled for reverse-geocode");
            return CompletableFuture.failedFuture(new ServiceException("Google Maps disabled"));
        }

        return callGoogleMaps(client ->
                client.get()
                        .uri(GoogleConstants.GEOCODE_BASE_URL, uriBuilder -> uriBuilder
                                .queryParam(GoogleConstants.PARAM_LATLNG, formatCoordinates(request.getLat(), request.getLon()))
                                .queryParam(GoogleConstants.PARAM_LANGUAGE, request.getLanguage())
                                .queryParam(GoogleConstants.PARAM_KEY, apiKey)
                                .build())
                        .retrieve()
                        .bodyToMono(SimpleGeocodingResponse.class)
                        .map(googleMapConverter::fromSimpleGeocodingResponse)
                        .doOnSuccess(marker -> log.info("Reverse geocoding successful: {}", marker.getAddress()))
                        .doOnError(error -> log.error("Reverse geocoding failed for coordinates: {},{}",
                                request.getLat(), request.getLon(), error))
        );
    }

    @Override
    public CompletableFuture<RouteResponseDto> getDirections(DirectionsRequest request) {
        if (!config.getGoogleMaps().isDirections()) {
            log.info("Google Maps is disabled for directions");
            return CompletableFuture.failedFuture(new ServiceException("Google Maps disabled"));
        }

        boolean multiStoppageRequest = !CollectionUtils.isEmpty(request.getWaypoints());
        String fields = GoogleConstants.ROUTES_FIELD_MASK +
                (multiStoppageRequest ? "," + GoogleConstants.ROUTES_FIELD_MULTI_LEG : "");

        return callGoogleMaps(client -> client.post()
                .uri(GoogleConstants.ROUTES_API_URL)
                .header("Content-Type", "application/json")
                .header(GoogleConstants.API_KEY_HEADER, apiKey)
                .header(GoogleConstants.FIELD_MASK_HEADER, fields)
                .bodyValue(googleMapConverter.buildDirectionsRequest(request))
                .retrieve()
                .bodyToMono(String.class)
                .map(resp -> processDirectionsResponse(resp, request.getMode()))
                .doOnSuccess(routes -> log.info("Routes API successful: {} route(s)",
                        routes.getRoutes() != null ? routes.getRoutes().size() : 0))
                .doOnError(error -> log.error("Routes API failed for route: ({},{}) to ({},{})",
                        request.getOrigin().getLatitude(), request.getOrigin().getLongitude(),
                        request.getDestination().getLatitude(), request.getDestination().getLongitude(), error)));
    }

    private RouteResponseDto processDirectionsResponse(String response, TravelMode travelMode) {
        RouteResponseV2 routeData = googleMapConverter.parseRoutesApiToRouteResponseDtoV2(response, travelMode);
        if (config.getGoogleMaps().isRouteSave()) {
            CompletableFuture.runAsync(() -> routeDataService.saveRouteData(routeData));
        }
        return routeData.toRouteResponseDto("Google");
    }

    private <T> CompletableFuture<T> callGoogleMaps(Function<WebClient, Mono<T>> apiCall) {
        CompletableFuture<T> future = new CompletableFuture<>();

        try {
            apiCall.apply(webClient)
                    .doOnSuccess(future::complete)
                    .doOnError(error -> future.completeExceptionally(mapToServiceException(error)))
                    .onErrorMap(this::mapToServiceException)
                    .subscribe(result -> {
                    }, error -> {
                    });
        } catch (Exception e) {
            log.error("Failed to initiate Google Maps API call", e);
            future.completeExceptionally(new ServiceException("Google Maps API call failed", e));
        }

        return future;
    }

    private ServiceException mapToServiceException(Throwable error) {
        if (error instanceof WebClientResponseException webError) {
            return switch (webError.getStatusCode().value()) {
                case 400 -> new ServiceException("Invalid request parameters");
                case 401, 403 -> new ServiceException("Authentication failed - check API key");
                case 429 -> new ServiceException("Rate limit exceeded");
                case 500, 502, 503 -> new ServiceException("Google Maps service temporarily unavailable");
                default -> new ServiceException("Google Maps API error (HTTP " + webError.getStatusCode() + ")");
            };
        }

        if (error instanceof ServiceException serviceError) {
            return serviceError;
        }

        return new ServiceException("Unexpected Google Maps error: " + error.getMessage(), error);
    }

    private String formatCoordinates(Double lat, Double lon) {
        return String.format("%.6f,%.6f", lat, lon);
    }
}