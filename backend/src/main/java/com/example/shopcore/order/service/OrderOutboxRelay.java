package com.example.shopcore.order.service;

import com.example.shopcore.order.entity.OutboxEvent;
import com.example.shopcore.order.enums.OutboxStatus;
import com.example.shopcore.order.repository.OutboxEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderOutboxRelay {
    private static final int MAX_ATTEMPTS = 5;

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${shopcore.kafka.topics.order-events}")
    private String orderTopic;
    @Scheduled(fixedDelayString = "${shopcore.kafka.relay-delay-ms:5000}")
    public void publishPendingOrderEvents() {
        List<OutboxEvent> outboxEvents = outboxEventRepository.findTop10ByStatusOrderByCreatedAtAscIdAsc(OutboxStatus.PENDING);
        for(OutboxEvent outboxEvent : outboxEvents) {
            String json;
            try {
                json = objectMapper.writeValueAsString(outboxEvent.getPayload());
            } catch (JsonProcessingException e) {
                outboxEvent.setAttemptCount(outboxEvent.getAttemptCount() + 1);
                if (outboxEvent.getAttemptCount() >= MAX_ATTEMPTS) {
                    outboxEvent.setStatus(OutboxStatus.FAILED);
                }
                outboxEventRepository.save(outboxEvent);
                log.error("Cannot create JSON for outbox event: {}", outboxEvent.getId(), e);
                continue;
            }
            try {
                kafkaTemplate.send(
                        orderTopic,
                        outboxEvent.getOrderId().toString(),
                        json
                ).get(10, TimeUnit.SECONDS);

                outboxEvent.setStatus(OutboxStatus.PUBLISHED);
                outboxEvent.setPublishedAt(Instant.now());


            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Outbox relay interrupted while sending event: {}", outboxEvent.getId(), e);
                return;
            } catch (Exception e) {
                outboxEvent.setAttemptCount(outboxEvent.getAttemptCount() + 1);
                if (outboxEvent.getAttemptCount() >= MAX_ATTEMPTS) {
                    outboxEvent.setStatus(OutboxStatus.FAILED);
                }
                log.error("Kafka publishing failed: {}", outboxEvent.getId(), e);
            }

            outboxEventRepository.save(outboxEvent);

        }
    }
}
