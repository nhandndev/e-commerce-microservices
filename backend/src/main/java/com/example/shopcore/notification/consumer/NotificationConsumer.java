package com.example.shopcore.notification.consumer;

import com.example.shopcore.notification.enums.NotificationType;
import com.example.shopcore.notification.service.NotificationService;
import com.example.shopcore.order.dto.event.OrderEventMessage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class NotificationConsumer {
    private final ObjectMapper objectMapper;
    private final NotificationService notificationService;

    @KafkaListener(
            topics = "${shopcore.kafka.topics.order-events}",
            groupId = "${shopcore.kafka.groups.notification}"
    )
    public void receiveOrderEvent(String eventJson) throws JsonProcessingException {
        OrderEventMessage event = objectMapper.readValue(eventJson, OrderEventMessage.class);
        NotificationType notificationType = NotificationType.valueOf(event.getEventType().name());
        notificationService.saveOrderNotification(event.getUserId(),event.getOrderId(),notificationType);

    }
}
