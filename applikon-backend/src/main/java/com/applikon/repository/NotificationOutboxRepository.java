package com.applikon.repository;

import com.applikon.entity.NotificationOutboxEntry;
import com.applikon.entity.OutboxStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotificationOutboxRepository extends JpaRepository<NotificationOutboxEntry, Long> {

    List<NotificationOutboxEntry> findTop50ByStatusOrderByCreatedAtAsc(OutboxStatus status);

    Optional<NotificationOutboxEntry> findByIdempotencyKey(String key);
}
