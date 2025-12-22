package com.technonext.map_service.kafka.consumer;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.map_service.kafka.data.PlaceData;
import com.technonext.map_service.kafka.utils.KafkaConsumerHelper;
import com.technonext.map_service.service.PlaceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.errors.RetriableException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class PlaceKafkaConsumer {
    private final ObjectMapper objectMapper;
    private final PlaceService placeService;
    private final KafkaConsumerHelper kafkaConsumerHelper;

    public PlaceKafkaConsumer(@Qualifier("camelCaseObjectMapper") ObjectMapper objectMapper, PlaceService placeService, KafkaConsumerHelper kafkaConsumerHelper) {
        this.objectMapper = objectMapper;
        this.placeService = placeService;
        this.kafkaConsumerHelper = kafkaConsumerHelper;
    }

    @KafkaListener(topics = "${spring.kafka.topics.places.name}")
    @Retryable(maxAttempts = 2, retryFor = {RetriableException.class})
    public void handleMessage(ConsumerRecord<String, String> message, Acknowledgment ack) {
        log.info("Received place info: key={} value={}", message.key(), message.value());

        try {
            List<PlaceData> places = objectMapper.readValue(message.value(), new TypeReference<>() {});
            placeService.savePlaces(places);
            ack.acknowledge();
        } catch (JsonProcessingException e) {
            log.error(e.getMessage());
            kafkaConsumerHelper.sendToDeadLetter(message, e, ack);
        }
    }
}
