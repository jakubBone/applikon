package com.applikon.repository;

import com.applikon.entity.KnownDevice;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
public class KnownDeviceRepositoryTest {

    @Autowired
    KnownDeviceRepository knownDeviceRepository;

    @Test
    void otherUserWithSameFingerprint_returnsFalse(){
        UUID uuid1 = UUID.randomUUID();
        UUID uuid2 = UUID.randomUUID();
        String sameFingerprint = UUID.randomUUID().toString();

        knownDeviceRepository.saveAndFlush(
                new KnownDevice(uuid1, sameFingerprint, LocalDateTime.now()));

        boolean user1HasDevice = knownDeviceRepository.existsByUserIdAndFingerprintHash(uuid1, sameFingerprint);
        boolean user2HasDevice = knownDeviceRepository.existsByUserIdAndFingerprintHash(uuid2, sameFingerprint);

        assertTrue(user1HasDevice);
        assertFalse(user2HasDevice);
    }

    @Test
    void sameUserSameFingerprint_isRejected(){
        UUID uuid = UUID.randomUUID();
        String fingerprint = UUID.randomUUID().toString();

        knownDeviceRepository.saveAndFlush(new  KnownDevice(uuid, fingerprint, LocalDateTime.now()));

        assertThrows(DataIntegrityViolationException.class, () ->
                knownDeviceRepository.saveAndFlush(new KnownDevice(uuid, fingerprint, LocalDateTime.now())));
    }
}
