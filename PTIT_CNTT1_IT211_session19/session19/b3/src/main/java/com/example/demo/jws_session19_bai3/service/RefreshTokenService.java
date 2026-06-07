package com.example.demo.jws_session19_bai3.service;

import com.example.demo.jws_session19_bai3.entity.RefreshToken;
import com.example.demo.jws_session19_bai3.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final long refreshTokenDurationMs;

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            @Value("${app.jwt.refresh-token-duration-ms:604800000}") long refreshTokenDurationMs
    ) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenDurationMs = refreshTokenDurationMs;
    }

    @Transactional
    public RefreshToken createRefreshToken(Long userId, String deviceId) {
        validateUserId(userId);
        String resolvedDeviceId = resolveOrCreateDeviceId(deviceId);

        refreshTokenRepository.deleteByUserIdAndDeviceId(userId, resolvedDeviceId);
        refreshTokenRepository.flush();

        RefreshToken refreshToken = new RefreshToken(
                userId,
                resolvedDeviceId,
                UUID.randomUUID().toString(),
                Instant.now().plusMillis(refreshTokenDurationMs)
        );

        return refreshTokenRepository.save(refreshToken);
    }

    @Transactional(readOnly = true)
    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    @Transactional
    public RefreshToken verifyExpiration(RefreshToken refreshToken) {
        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(refreshToken);
            throw new IllegalStateException("Refresh token has expired");
        }

        return refreshToken;
    }

    @Transactional
    public long revokeToken(String token) {
        if (!StringUtils.hasText(token)) {
            return 0;
        }

        return refreshTokenRepository.deleteByToken(token.trim());
    }

    @Transactional
    public long logoutCurrentDevice(Long userId, String deviceId) {
        validateUserId(userId);
        String requiredDeviceId = requireDeviceId(deviceId);
        return refreshTokenRepository.deleteByUserIdAndDeviceId(userId, requiredDeviceId);
    }

    @Transactional
    public long logoutAllDevices(Long userId) {
        validateUserId(userId);
        return refreshTokenRepository.deleteByUserId(userId);
    }

    @Transactional
    public long cleanupExpiredRefreshTokens() {
        return refreshTokenRepository.deleteByExpiryDateBefore(Instant.now());
    }

    private String resolveOrCreateDeviceId(String deviceId) {
        if (StringUtils.hasText(deviceId)) {
            return deviceId.trim();
        }

        return UUID.randomUUID().toString();
    }

    private String requireDeviceId(String deviceId) {
        if (!StringUtils.hasText(deviceId)) {
            throw new IllegalArgumentException("deviceId is required for current-device logout");
        }

        return deviceId.trim();
    }

    private void validateUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("userId must be a positive number");
        }
    }
}
