package com.technonext.map_service.kafka.utils;

import com.technonext.map_service.kafka.data.PlaceData;
import com.technonext.map_service.kafka.producer.KafkaProducer;
import com.technonext.map_service.model.entity.MapLocations;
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

    public void producePlacesKafkaMessage(List<MapLocations> mapLocationsList) {
        if (mapLocationsList.isEmpty()) {
            return;
        }

        kafkaProducer.send(placesTopic, mapLocationsList.stream()
                .map(mapLocations -> PlaceData.builder()
                        .name(mapLocations.getName())
                        .address(mapLocations.getAddress())
                        .latitude(mapLocations.getLatitude().doubleValue())
                        .longitude(mapLocations.getLongitude().doubleValue())
                        .placeId(mapLocations.getGivenPlaceId())
                        .source(PlaceSource.valueOf(mapLocations.getSource()))
                        .categories(mapLocations.getCategories().stream().map(PlaceCategory::valueOf).toList())
                        .h3CellIndexRes13(mapLocations.getH3CellIndex())
                        .language(mapLocations.getLanguage())
                        .build()
                ).toList());
    }
}
