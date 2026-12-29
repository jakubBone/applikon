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

    public void enqueueWelcome(User user, String userAgent, String ip) {
        String idempotencyKey = "WELCOME:" + user.getId();

        createOutboxRecord(
                user,
                userAgent,
                ip,
                idempotencyKey,
                NotificationType.WELCOME
        );
    }

    public void enqueueNewDeviceLogin(User user, String userAgent, String ip){
        String fingerprintHash = deviceFingerprintService.hashFingerprint(userAgent, ip);

        String idempotencyKey = "NEW_DEVICE_LOGIN:" + user.getId() + ":" + fingerprintHash;

        createOutboxRecord(
                user,
                userAgent,
                ip,
                idempotencyKey,
                NotificationType.NEW_DEVICE_LOGIN
        );
    }

    private void createOutboxRecord(User user, String userAgent, String ip, String idempotencyKey, NotificationType type){
        if(notificationOutboxRepository.existsByIdempotencyKey(idempotencyKey)){
            return;
        }

        String truncatedUserAgent = deviceFingerprintService.truncateUserAgent(userAgent);

        String payload;
        try {
            payload = objectMapper.writeValueAsString(
                    new NotificationPayload(
                            user.getName(),
                            truncatedUserAgent,
                            ip,
                            Instant.now())
            );
        } catch (JsonProcessingException e) {
            // writeValueAsString declares a checked exception, but this payload is only
            // strings and an Instant, so it cannot fail in practice
            throw new IllegalStateException("Could not serialize notification payload", e);
        }

        NotificationOutboxEntry outboxEntry = new NotificationOutboxEntry(
                user.getId(),
                type,
                user.getEmail(),
                payload,
                idempotencyKey);

        notificationOutboxRepository.save(outboxEntry);
    }

    record NotificationPayload(String name, String userAgent, String ip, Instant loggedInAt){}
}

