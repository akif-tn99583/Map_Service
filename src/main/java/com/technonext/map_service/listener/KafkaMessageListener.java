package com.technonext.map_service.listener;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.map_service.model.dto.response.LocationMarker;
import com.technonext.map_service.model.entity.GeoCoding;
import com.technonext.map_service.model.enums.PlaceCategory;
import com.technonext.map_service.model.enums.PlaceSource;
import com.technonext.map_service.model.tripFinderDtos.LocationDTO;
import com.technonext.map_service.model.tripFinderDtos.TripSearchRequestDTO;
import com.technonext.map_service.repository.GeoCodingRepository;
import com.technonext.map_service.service.H3Service;
import com.technonext.map_service.service.LocalMapService;
import com.technonext.map_service.service.impl.LocalDbMapServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class KafkaMessageListener {

    private final ObjectMapper objectMapper;
    private final LocalMapService localMapService;


    @KafkaListener(topics = "trip-finder-user-topic")
    public void handleMessage(String tripSearch) throws JsonProcessingException {
        log.info("Received trip search: {}", tripSearch);
        TripSearchRequestDTO tripSearchDto = objectMapper.readValue(tripSearch, TripSearchRequestDTO.class);
        List<LocationMarker> locationMarkers = new ArrayList<>();
        locationMarkers.add(convertToLocationMarker(tripSearchDto.getSourceLocation()));
        locationMarkers.add(convertToLocationMarker(tripSearchDto.getPickup()));
        locationMarkers.add(convertToLocationMarker(tripSearchDto.getDrop()));
        locationMarkers.add(convertToLocationMarker(tripSearchDto.getDestination()));
        localMapService.saveLocationData(locationMarkers);
    }

    private LocationMarker convertToLocationMarker(LocationDTO locationDTO) {
        return LocationMarker.builder()
                .lat(locationDTO.getLat())
                .lng(locationDTO.getLng())
                .name(locationDTO.getAddress())
                .address(locationDTO.getAddress())
                .category(List.of(PlaceCategory.valueOf(locationDTO.getCategory().name())))
                .source(PlaceSource.valueOf(locationDTO.getSource().name()))
                .build();
    }


}