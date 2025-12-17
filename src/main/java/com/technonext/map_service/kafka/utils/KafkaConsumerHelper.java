package com.technonext.map_service.kafka.utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Log4j2
@Component
@RequiredArgsConstructor
public class KafkaConsumerHelper {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${spring.kafka.topics.dlq.name}")
    private String dlqTopic;

    public void sendToDeadLetter(ConsumerRecord<String, String> message, Exception ex, Acknowledgment ack) {
        sendToDeadLetter(message, ex, ack, null);
    }

    public void sendToDeadLetter(ConsumerRecord<String, String> message, Exception ex,
                                 Acknowledgment ack, Map<String, Object> additionalContext) {

        Map<String, Object> dlqMessage = new HashMap<>();
        dlqMessage.put("Key", message.key());
        dlqMessage.put("Value", message.value());
        dlqMessage.put("Error", ex.getMessage());
        dlqMessage.put("ErrorType", ex.getClass().getName());
        dlqMessage.put("StackTrace", getStackTraceAsString(ex));
        dlqMessage.put("Topic", message.topic());
        dlqMessage.put("Partition", message.partition());
        dlqMessage.put("Offset", message.offset());
        dlqMessage.put("Timestamp", System.currentTimeMillis());

        // Add additional context
        if (additionalContext != null && !additionalContext.isEmpty()) {
            dlqMessage.put("Context", additionalContext);
        }

        try {
            kafkaTemplate.send(dlqTopic, message.key() != null ? message.key() : "", dlqMessage);
            log.info("Message sent to DLQ with context: topic={} key={} originalTopic={} error={}",
                    dlqTopic, message.key(), message.topic(), ex.getMessage());
        } catch (Exception dlqException) {
            log.error("Failed to send message to DLQ: topic={} key={}",
                    dlqTopic, message.key(), dlqException);
        } finally {
            ack.acknowledge();
        }
    }

    private String getStackTraceAsString(Exception ex) {
        if (ex == null) return "";

        StringBuilder sb = new StringBuilder();
        sb.append(ex.getClass().getName()).append(": ").append(ex.getMessage()).append("\n");

        for (StackTraceElement element : ex.getStackTrace()) {
            sb.append("\tat ").append(element.toString()).append("\n");
            // Limit stack trace to first 10 elements to avoid huge DLQ messages
            if (sb.length() > 2000) {
                sb.append("\t... (truncated)");
                break;
            }
        }

        return sb.toString();
    }
}
