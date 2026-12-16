package com.applikon.service.notification;

import com.applikon.entity.*;
import com.applikon.repository.NotificationOutboxRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class NotificationOutboxService {
    private final DeviceFingerprintService deviceFingerprintService;
    private final NotificationOutboxRepository  notificationOutboxRepository;
    private final ObjectMapper objectMapper;

    public NotificationOutboxService(DeviceFingerprintService deviceFingerprintService, NotificationOutboxRepository notificationOutboxRepository, ObjectMapper objectMapper) {
        this.deviceFingerprintService = deviceFingerprintService;
        this.notificationOutboxRepository = notificationOutboxRepository;
        this.objectMapper = objectMapper;
    }

    // The idempotency key is WELCOME:userId and NEW_DEVICE_LOGIN:userId:fingerprintHash.
    public void enqueueWelcome(User user, String userAgent, String ip) throws JsonProcessingException {
        String idempotencyKey = "WELCOME:" + user.getId();

        String payload = objectMapper.writeValueAsString(
                new NotificationPayload(
                        user.getName(),
                        userAgent,
                        ip,
                        Instant.now())
        );

        NotificationOutboxEntry outboxEntry = new NotificationOutboxEntry(
                user.getId(),
                NotificationType.WELCOME,
                user.getEmail(),
                payload,
                idempotencyKey);

        if (notificationOutboxRepository.findByIdempotencyKey(idempotencyKey).isPresent()) {
            return;
        }

        notificationOutboxRepository.save(outboxEntry);
    }

    record NotificationPayload(String name, String userAgent, String ip, Instant loggedInAt){}
}

