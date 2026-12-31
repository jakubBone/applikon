package com.applikon.service.notification;

import com.applikon.entity.KnownDevice;
import com.applikon.repository.KnownDeviceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeviceFingerprintServiceTest {

    private static final int MAX_USER_AGENT_LENGTH = 255;

    private static final UUID USER_ID = UUID.randomUUID();
    private static final String USER_AGENT = "userAgent";
    private static final String IP = "1.2.3.4";

    @Mock
    KnownDeviceRepository knownDeviceRepository;

    @InjectMocks
    DeviceFingerprintService deviceFingerprintService;

    @Test
    void checkAndRecord_noKnownDevice_returnsFirstDevice() {
        DeviceCheckResult result = deviceFingerprintService.checkAndRecord(USER_ID, USER_AGENT, IP);

        assertEquals(DeviceCheckResult.FIRST_DEVICE, result);
        verify(knownDeviceRepository).save(any(KnownDevice.class));
    }

    @Test
    void checkAndRecord_sameDeviceAgain_returnsKnown() {
        when(knownDeviceRepository.existsByUserIdAndFingerprintHash(eq(USER_ID), anyString()))
                .thenReturn(true);

        DeviceCheckResult result = deviceFingerprintService.checkAndRecord(USER_ID, USER_AGENT, IP);

        assertEquals(DeviceCheckResult.KNOWN, result);
        verify(knownDeviceRepository, never()).save(any(KnownDevice.class));
    }

    @Test
    void checkAndRecord_otherDeviceKnown_returnsNewDevice() {
        when(knownDeviceRepository.existsByUserId(USER_ID))
                .thenReturn(true);

        DeviceCheckResult result = deviceFingerprintService.checkAndRecord(USER_ID, USER_AGENT, IP);

        assertEquals(DeviceCheckResult.NEW_DEVICE, result);
        verify(knownDeviceRepository).save(any(KnownDevice.class));
    }

    @Test
    void checkAndRecord_concurrentInsertRejected_returnsKnown() {
        when(knownDeviceRepository.save(any(KnownDevice.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate"));

        DeviceCheckResult result = deviceFingerprintService.checkAndRecord(USER_ID, USER_AGENT, IP);

        assertEquals(DeviceCheckResult.KNOWN, result);
    }
}
