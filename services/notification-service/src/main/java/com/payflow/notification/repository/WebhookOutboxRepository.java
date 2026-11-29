package com.payflow.notification.repository;

import com.payflow.notification.entity.WebhookOutbox;
import com.payflow.notification.entity.WebhookStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface WebhookOutboxRepository extends JpaRepository<WebhookOutbox, UUID> {

  boolean existsByEventIdAndEventType(UUID eventId, String eventType);

  List<WebhookOutbox> findTop50ByStatusAndNextAttemptAtBefore(WebhookStatus status, Instant now);
}