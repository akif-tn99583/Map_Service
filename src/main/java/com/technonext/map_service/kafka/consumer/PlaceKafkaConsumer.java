package com.technonext.map_service.kafka.consumer;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.map_service.kafka.data.KafkaPlacesData;
import com.technonext.map_service.kafka.data.PlaceData;
import com.technonext.map_service.kafka.utils.KafkaConsumerHelper;
import com.technonext.map_service.service.PlaceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.errors.RetriableException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
@Profile("api")
public class PlaceKafkaConsumer {
    @Qualifier("camelCaseObjectMapper")
    private final ObjectMapper objectMapper;
    private final PlaceService placeService;
    private final KafkaConsumerHelper kafkaConsumerHelper;

    @KafkaListener(topics = "${spring.kafka.topics.places.name}")
    @Retryable(maxAttempts = 2, retryFor = {RetriableException.class})
    public void handleMessage(ConsumerRecord<String, String> message, Acknowledgment ack) {
        log.info("Received place info: key={} value={}", message.key(), message.value());

        try {
            KafkaPlacesData payload = objectMapper.readValue(message.value(), new TypeReference<>() {});
            placeService.savePlaces(payload.getPlaces());
            ack.acknowledge();
        } catch (JsonProcessingException e) {
            log.error(e.getMessage());
            kafkaConsumerHelper.sendToDeadLetter(message, e, ack);
        }
    }
}
