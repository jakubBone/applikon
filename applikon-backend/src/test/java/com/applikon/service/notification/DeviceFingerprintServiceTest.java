package com.applikon.service.notification;

import com.applikon.entity.KnownDevice;
import com.applikon.repository.KnownDeviceRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("DeviceFingerprintService test")
public class DeviceFingerprintServiceTest {

    private static final int MAX_USER_AGENT_LENGTH = 255;

    @Mock
    KnownDeviceRepository knownDeviceRepository;

    @InjectMocks
    DeviceFingerprintService deviceFingerprintService;

    // 1. User with no known device → FIRST_DEVICE.
    // Same fingerprint again → KNOWN, no new row in known_devices.

    // 2. User with one known device, different fingerprint → NEW_DEVICE

    // public DeviceCheckResult checkAndRecord(UUID userId, String userAgent, String ip) {

    @Test
    void checkAndRecord_noKnownDevice_returnsFirstDevice(){
        UUID uuid = UUID.randomUUID();
        String userAgent = "userAgent";
        String deviceId = "1.2.3.4";

        DeviceCheckResult result = deviceFingerprintService.checkAndRecord(uuid,userAgent,deviceId);

        assertEquals(DeviceCheckResult.FIRST_DEVICE, result);
        verify(knownDeviceRepository).save(any(KnownDevice.class));
    }

    @Test
    void checkAndRecord_sameDeviceAgain_returnsKnown(){
        UUID uuid = UUID.randomUUID();
        String userAgent = "userAgent";
        String deviceId = "1.2.3.4";

        when(knownDeviceRepository.existsByUserIdAndFingerprintHash(eq(uuid), anyString())).thenReturn(true);

        DeviceCheckResult result = deviceFingerprintService.checkAndRecord(uuid,userAgent,deviceId);

        assertEquals(DeviceCheckResult.KNOWN, result);
        verify(knownDeviceRepository, never()).save(any(KnownDevice.class));
    }

    @Test
    void checkAndRecord_differentDevice_returnNewDevice(){
        UUID uuid = UUID.randomUUID();
        String userAgent = "userAgent";
        String deviceId = "1.2.3.4";
        when(knownDeviceRepository.existsByUserId(eq(uuid))).thenReturn(true);

        InOrder inOrder = inOrder(knownDeviceRepository);

        DeviceCheckResult result = deviceFingerprintService.checkAndRecord(uuid,userAgent,deviceId);

        assertEquals(DeviceCheckResult.NEW_DEVICE, result);
        inOrder.verify(knownDeviceRepository).existsByUserId(uuid);
        inOrder.verify(knownDeviceRepository).save(any(KnownDevice.class));


    }

}
