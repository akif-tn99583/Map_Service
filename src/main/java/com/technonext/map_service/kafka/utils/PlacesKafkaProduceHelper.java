package com.technonext.map_service.kafka.utils;

import com.technonext.map_service.kafka.data.KafkaPlacesData;
import com.technonext.map_service.kafka.data.PlaceData;
import com.technonext.map_service.kafka.producer.KafkaProducer;
import com.technonext.map_service.model.entity.MapLocation;
import com.technonext.map_service.model.enums.PlaceCategory;
import com.technonext.map_service.model.enums.PlaceSource;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PlacesKafkaProduceHelper {

    private final KafkaProducer kafkaProducer;

    @Value("${spring.kafka.topics.places.name}")
    private String placesTopic;

    public void producePlacesKafkaMessage(List<MapLocation> mapLocationList) {
        if (mapLocationList.isEmpty()) {
            return;
        }

        kafkaProducer.send(placesTopic, new KafkaPlacesData(mapLocationList.stream()
                .map(mapLocation -> PlaceData.builder()
                        .name(mapLocation.getName())
                        .address(mapLocation.getAddress())
                        .latitude(mapLocation.getLatitude().doubleValue())
                        .longitude(mapLocation.getLongitude().doubleValue())
                        .placeId(mapLocation.getGivenPlaceId())
                        .source(PlaceSource.valueOf(mapLocation.getSource()))
                        .categories(mapLocation.getCategories().stream().map(PlaceCategory::valueOf).toList())
                        .h3CellIndexRes13(mapLocation.getH3CellIndex())
                        .language(mapLocation.getLanguage())
                        .build()
                ).toList()));
    }
}
