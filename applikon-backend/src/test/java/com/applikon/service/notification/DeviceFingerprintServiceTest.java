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
import org.springframework.dao.DataIntegrityViolationException;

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

    /*
    Enqueuing the same event twice is a no-op (unique constraint on idempotency_key, caught and ignored, not thrown as a request-failing error).
    Two different new devices on the same day → two NEW_DEVICE_LOGIN rows.
    The payload holds User-Agent, IP and login time.
    */

    @Test
    void checkAndRecord_noKnownDevice_returnsFirstDevice(){
        UUID uuid = UUID.randomUUID();
        String userAgent = "userAgent";
        String deviceId = "1.2.3.4";

        DeviceCheckResult result = deviceFingerprintService.checkAndRecord(uuid, userAgent, deviceId);

        assertEquals(DeviceCheckResult.FIRST_DEVICE, result);
        verify(knownDeviceRepository).save(any(KnownDevice.class));
    }

    @Test
    void checkAndRecord_sameDeviceAgain_returnsKnown(){
        UUID uuid = UUID.randomUUID();
        String userAgent = "userAgent";
        String deviceId = "1.2.3.4";

        when(knownDeviceRepository.existsByUserIdAndFingerprintHash(eq(uuid), anyString())).thenReturn(true);

        DeviceCheckResult result = deviceFingerprintService.checkAndRecord(uuid, userAgent, deviceId);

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

        DeviceCheckResult result = deviceFingerprintService.checkAndRecord(uuid, userAgent, deviceId);

        assertEquals(DeviceCheckResult.NEW_DEVICE, result);
        inOrder.verify(knownDeviceRepository).existsByUserId(uuid);
        inOrder.verify(knownDeviceRepository).save(any(KnownDevice.class));
    }

    @Test
    void checkAndRecord_differentDevice_returnFirstDevice(){
        UUID uuid = UUID.randomUUID();
        String userAgent = "userAgent";
        String deviceId = "1.2.3.4";
        when(knownDeviceRepository.existsByUserId(eq(uuid))).thenReturn(false);

        InOrder inOrder = inOrder(knownDeviceRepository);

        DeviceCheckResult result = deviceFingerprintService.checkAndRecord(uuid, userAgent, deviceId);

        assertEquals(DeviceCheckResult.FIRST_DEVICE, result);
        inOrder.verify(knownDeviceRepository).existsByUserId(uuid);
        inOrder.verify(knownDeviceRepository).save(any(KnownDevice.class));
    }

    @Test
    void checkAndRecord_simultaneousInsertsOfSameFingerPrint_returnReturnKnown(){
        UUID uuid = UUID.randomUUID();
        String userAgent = "userAgent";
        String deviceId = "1.2.3.4";

        when(knownDeviceRepository.save(any(KnownDevice.class))).
                thenReturn(new KnownDevice())
                .thenThrow(new DataIntegrityViolationException("duplicate"));

        DeviceCheckResult first = deviceFingerprintService.checkAndRecord(uuid, userAgent, deviceId);
        DeviceCheckResult second = deviceFingerprintService.checkAndRecord(uuid, userAgent, deviceId);

        assertEquals(DeviceCheckResult.FIRST_DEVICE, first);
        assertEquals(DeviceCheckResult.KNOWN, second);
        verify(knownDeviceRepository, times(2)).existsByUserIdAndFingerprintHash(eq(uuid), anyString());
    }

    @Test
    void checkAndRecord_twoDifferentDevices_returnFirstThanNew(){
        UUID uuid = UUID.randomUUID();
        String userAgent1 = "userAgent1";
        String userAgent2 = "userAgent2";
        String deviceId1 = "1.2.3.4";
        String deviceId2 = "5.6.7.8";

        when(knownDeviceRepository.existsByUserId(eq(uuid)))
                .thenReturn(false)
                .thenReturn(true);

        DeviceCheckResult first = deviceFingerprintService.checkAndRecord(uuid, userAgent1, deviceId1);
        DeviceCheckResult second = deviceFingerprintService.checkAndRecord(uuid, userAgent2, deviceId2);

        assertEquals(DeviceCheckResult.FIRST_DEVICE, first);
        assertEquals(DeviceCheckResult.NEW_DEVICE, second);
        verify(knownDeviceRepository, times(2)).save(any(KnownDevice.class));
    }

}
