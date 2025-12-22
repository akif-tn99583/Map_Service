package com.technonext.map_service.kafka.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Log4j2
@Component
@RequiredArgsConstructor
public class KafkaProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public <T> void send(String topic, String key, T payload) {
        sendInternal(topic, key, payload);
    }

    public <T> void send(String topic, T payload) {
        sendInternal(topic, null, payload);
    }

    private <T> void sendInternal(String topic, String key, T payload) {
        CompletableFuture<SendResult<String, Object>> future = StringUtils.isNotBlank(key) ?
                kafkaTemplate.send(topic, key, payload) :
                kafkaTemplate.send(topic, payload);
        future.thenAccept(result -> {
            if (result != null && result.getRecordMetadata() != null) {
                log.info("Message sent successfully to topic={} partition={} offset={}",
                        result.getRecordMetadata().topic(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        }).exceptionally(ex -> {
            log.error("Failed to send message to topic={}", topic, ex);
            return null;
        });
    }
}
