package com.applikon.service.notification;

import com.applikon.repository.KnownDeviceRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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



}
