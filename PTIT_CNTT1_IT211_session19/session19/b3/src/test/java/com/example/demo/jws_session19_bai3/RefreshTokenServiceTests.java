package com.example.demo.jws_session19_bai3;

import com.example.demo.jws_session19_bai3.entity.RefreshToken;
import com.example.demo.jws_session19_bai3.repository.RefreshTokenRepository;
import com.example.demo.jws_session19_bai3.service.RefreshTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class RefreshTokenServiceTests {

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @BeforeEach
    void setUp() {
        refreshTokenRepository.deleteAll();
    }

    @Test
    void createRefreshTokenAssignsDeviceIdAndReplacesTokenForSameDevice() {
        RefreshToken firstToken = refreshTokenService.createRefreshToken(1L, "phone");
        RefreshToken secondToken = refreshTokenService.createRefreshToken(1L, "phone");

        assertEquals("phone", secondToken.getDeviceId());
        assertEquals(1, refreshTokenRepository.count());
        assertFalse(refreshTokenRepository.findByToken(firstToken.getToken()).isPresent());
        assertTrue(refreshTokenRepository.findByToken(secondToken.getToken()).isPresent());
    }

    @Test
    void createRefreshTokenGeneratesDeviceIdWhenClientDoesNotSendOne() {
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(1L, " ");

        assertNotNull(refreshToken.getDeviceId());
        assertFalse(refreshToken.getDeviceId().isBlank());
    }

    @Test
    void logoutCurrentDeviceKeepsOtherDevicesActive() {
        refreshTokenService.createRefreshToken(1L, "phone");
        refreshTokenService.createRefreshToken(1L, "tablet");

        long deletedTokens = refreshTokenService.logoutCurrentDevice(1L, "phone");

        assertEquals(1, deletedTokens);
        assertFalse(refreshTokenRepository.findByUserIdAndDeviceId(1L, "phone").isPresent());
        assertTrue(refreshTokenRepository.findByUserIdAndDeviceId(1L, "tablet").isPresent());
    }

    @Test
    void logoutAllDevicesDeletesOnlyTokensOfRequestedUser() {
        refreshTokenService.createRefreshToken(1L, "phone");
        refreshTokenService.createRefreshToken(1L, "tablet");
        refreshTokenService.createRefreshToken(2L, "phone");

        long deletedTokens = refreshTokenService.logoutAllDevices(1L);

        assertEquals(2, deletedTokens);
        assertFalse(refreshTokenRepository.findByUserIdAndDeviceId(1L, "phone").isPresent());
        assertFalse(refreshTokenRepository.findByUserIdAndDeviceId(1L, "tablet").isPresent());
        assertTrue(refreshTokenRepository.findByUserIdAndDeviceId(2L, "phone").isPresent());
    }

    @Test
    void cleanupExpiredRefreshTokensDeletesOnlyExpiredTokens() {
        RefreshToken expiredToken = refreshTokenRepository.save(new RefreshToken(
                1L,
                "old-phone",
                UUID.randomUUID().toString(),
                Instant.now().minusSeconds(60)
        ));
        RefreshToken activeToken = refreshTokenService.createRefreshToken(1L, "new-phone");

        long deletedTokens = refreshTokenService.cleanupExpiredRefreshTokens();

        assertEquals(1, deletedTokens);
        assertFalse(refreshTokenRepository.findByToken(expiredToken.getToken()).isPresent());
        assertTrue(refreshTokenRepository.findByToken(activeToken.getToken()).isPresent());
    }
}
