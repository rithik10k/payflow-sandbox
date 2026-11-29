package com.payflow.notification.consumer;

import com.payflow.notification.entity.WebhookOutbox;
import com.payflow.notification.entity.WebhookStatus;
import com.payflow.notification.event.PaymentEvent;
import com.payflow.notification.repository.WebhookOutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventConsumer {

  private final WebhookOutboxRepository outboxRepository;
  private final ObjectMapper objectMapper;

  @KafkaListener(topics = "payment-events")
  @Transactional
  public void onPaymentEvent(PaymentEvent event) {
    UUID eventId = event.getPaymentId();
    String eventType = event.getEventType();

    if (outboxRepository.existsByEventIdAndEventType(eventId, eventType)) {
      log.info("Event {}/{} already stored, skipping", eventId, eventType);
      return;
    }

    String payload;
    try {
      payload = objectMapper.writeValueAsString(event);
    } catch (Exception e) {
      throw new IllegalStateException("Could not serialise payment event " + eventId, e);
    }

    outboxRepository.save(WebhookOutbox.builder()
        .eventId(eventId)
        .eventType(eventType)
        .payload(payload)
        .status(WebhookStatus.PENDING)
        .attempts(0)
        .nextAttemptAt(Instant.now())
        .createdAt(Instant.now())
        .build());

    log.info("Stored webhook {} for payment {}", eventType, eventId);
  }
}