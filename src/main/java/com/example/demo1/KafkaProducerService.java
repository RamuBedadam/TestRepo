package com.example.demo1;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topic}")
    private String topic;

    /**
     * Send event asynchronously
     */
    public void sendEvent(UserEvent event) {
        String eventId = UUID.randomUUID().toString();
        event.setEventId(eventId);

        log.info("📤 Publishing event: eventId={}", eventId);

        Message<UserEvent> message = buildMessage(event, eventId);

        CompletableFuture<Void> future = kafkaTemplate.send(message)
                .handle((result, exception) -> {
                    if (exception != null) {
                        log.error("❌ Failed to send: {}", exception.getMessage());
                    } else {
                        log.info("✅ Sent: topic={}, partition={}, offset={}",
                                result.getRecordMetadata().topic(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                    return null;
                });
    }

    /**
     * Send event synchronously (wait for confirmation)
     */
    public void sendEventSync(UserEvent event) throws Exception {
        String eventId = UUID.randomUUID().toString();
        event.setEventId(eventId);

        log.info("📤 Publishing event (SYNC): eventId={}", eventId);

        Message<UserEvent> message = buildMessage(event, eventId);

        try {
            var result = kafkaTemplate.send(message).get();
            log.info("✅ Sent (SYNC): topic={}, partition={}, offset={}",
                    result.getRecordMetadata().topic(),
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset());
        } catch (Exception e) {
            log.error("❌ Failed (SYNC): {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Build Kafka message
     */
    private Message<UserEvent> buildMessage(UserEvent event, String eventId) {
        return MessageBuilder
                .withPayload(event)
                .setHeader(KafkaHeaders.TOPIC, topic)
                .setHeader("eventId", eventId)
                .setHeader("eventType", event.getEventType())
                .setHeader("kafka_messageKey", String.valueOf(event.getUserId()))
                .build();
    }
}