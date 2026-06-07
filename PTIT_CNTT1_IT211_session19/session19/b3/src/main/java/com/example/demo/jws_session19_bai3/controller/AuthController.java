package com.example.demo.jws_session19_bai3.controller;

import com.example.demo.jws_session19_bai3.dto.LogoutAllDevicesRequest;
import com.example.demo.jws_session19_bai3.dto.LogoutRequest;
import com.example.demo.jws_session19_bai3.service.RefreshTokenService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String DEVICE_ID_HEADER = "X-Device-Id";

    private final RefreshTokenService refreshTokenService;

    public AuthController(RefreshTokenService refreshTokenService) {
        this.refreshTokenService = refreshTokenService;
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(
            @RequestBody(required = false) LogoutRequest request,
            @RequestHeader(value = DEVICE_ID_HEADER, required = false) String deviceIdHeader
    ) {
        Long userId = requireUserId(request == null ? null : request.userId());
        String deviceId = resolveDeviceId(request == null ? null : request.deviceId(), deviceIdHeader);
        long revokedTokens = refreshTokenService.logoutCurrentDevice(userId, deviceId);

        return ResponseEntity.ok(Map.of(
                "message", "Logged out current device",
                "revokedTokens", revokedTokens
        ));
    }

    @PostMapping("/logoutAllDevices")
    public ResponseEntity<Map<String, Object>> logoutAllDevices(
            @RequestBody LogoutAllDevicesRequest request
    ) {
        Long userId = requireUserId(request == null ? null : request.userId());
        long revokedTokens = refreshTokenService.logoutAllDevices(userId);

        return ResponseEntity.ok(Map.of(
                "message", "Logged out all devices",
                "revokedTokens", revokedTokens
        ));
    }

    private Long requireUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "userId must be a positive number");
        }

        return userId;
    }

    private String resolveDeviceId(String requestDeviceId, String headerDeviceId) {
        if (StringUtils.hasText(requestDeviceId)) {
            return requestDeviceId.trim();
        }

        if (StringUtils.hasText(headerDeviceId)) {
            return headerDeviceId.trim();
        }

        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "deviceId is required for logout");
    }
}
