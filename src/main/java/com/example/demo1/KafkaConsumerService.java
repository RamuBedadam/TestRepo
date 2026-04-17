package com.example.demo1;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaConsumerService {

    private final UserService userService;

    @KafkaListener(topics = "${kafka.topic}", groupId = "${kafka.group-id}")
    public void consume(@Payload UserEvent event,
                        @Header(name = "kafka_receivedPartitionId") int partition,
                        @Header(name = "kafka_offset") long offset,
                        Acknowledgment acknowledgment) {

        log.info("📥 Event received: userId={}, partition={}, offset={}",
                event.getUserId(), partition, offset);

        try {
            if ("CREATE".equals(event.getEventType())) {
                userService.createUserFromEvent(event);
            } else if ("UPDATE".equals(event.getEventType())) {
                userService.updateUserFromEvent(event);
            } else if ("DELETE".equals(event.getEventType())) {
                userService.deleteUserFromEvent(event);
            }

            acknowledgment.acknowledge();
            log.info("✅ Event processed successfully");
        } catch (Exception e) {
            log.error("❌ Error processing event: {}", e.getMessage(), e);
            throw e;
        }
    }
}