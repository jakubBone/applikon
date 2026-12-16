package com.applikon.repository;

import com.applikon.entity.NotificationOutboxEntry;
import com.applikon.entity.NotificationType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
@ActiveProfiles("test")
public class NotificationOutboxRepositoryTest {

    @Autowired
    NotificationOutboxRepository notificationOutboxRepository;

    @Test
    void duplicateIdempotencyKey_isRejected() {
        UUID userId = UUID.randomUUID();
        String key = "WELCOME:"+userId;

        notificationOutboxRepository.saveAndFlush(
                new NotificationOutboxEntry(userId, NotificationType.WELCOME, "a@b.c", "{}", key));

        assertThrows(DataIntegrityViolationException.class, () ->
                notificationOutboxRepository.saveAndFlush(
                        new NotificationOutboxEntry(userId, NotificationType.WELCOME, "a@b.c", "{}", key)));
    }
}
