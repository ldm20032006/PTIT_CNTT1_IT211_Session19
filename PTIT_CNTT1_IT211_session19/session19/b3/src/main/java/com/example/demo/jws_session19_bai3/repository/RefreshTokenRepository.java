package com.example.demo.jws_session19_bai3.repository;

import com.example.demo.jws_session19_bai3.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    Optional<RefreshToken> findByUserIdAndDeviceId(Long userId, String deviceId);

    long deleteByToken(String token);

    long deleteByUserId(Long userId);

    long deleteByUserIdAndDeviceId(Long userId, String deviceId);

    long deleteByExpiryDateBefore(Instant expiryDate);
}
