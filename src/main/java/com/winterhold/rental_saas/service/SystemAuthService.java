package com.winterhold.rental_saas.service;

import com.winterhold.rental_saas.dto.request.auth.LoginRequest;
import com.winterhold.rental_saas.dto.response.auth.LoginResponse;
import com.winterhold.rental_saas.enums.system.SystemUserStatus;
import com.winterhold.rental_saas.exception.AppException;
import com.winterhold.rental_saas.exception.ErrorCode;
import com.winterhold.rental_saas.model.RefreshToken;
import com.winterhold.rental_saas.model.SystemUser;
import com.winterhold.rental_saas.repository.RefreshTokenRepository;
import com.winterhold.rental_saas.repository.SystemUserRepository;
import com.winterhold.rental_saas.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class SystemAuthService {
    private final SystemUserRepository systemUserRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Value("${app.jwt.refresh-token-expiry-days}")
    private int refreshTokenExpiryDays;

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_DURATION_MINUTES = 30; // Admin lock lâu hơn
    @Transactional
    public LoginResponse login(LoginRequest request, String ipAddress, String deviceInfo) {

        SystemUser systemUser = systemUserRepository.findByEmail(request.email())
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_CREDENTIALS));

        if (systemUser.isLocked()) {
            throw new AppException(ErrorCode.ACCOUNT_LOCKED);
        }

        if (systemUser.getStatus() != SystemUserStatus.ACTIVE) {
            throw new AppException(ErrorCode.ACCOUNT_INACTIVE);
        }

        if (!passwordEncoder.matches(request.password(), systemUser.getPasswordHash())) {
            systemUser.recordLoginFailure(MAX_FAILED_ATTEMPTS, LOCK_DURATION_MINUTES);
            systemUserRepository.save(systemUser);
            throw new AppException(ErrorCode.INVALID_CREDENTIALS);
        }

        systemUser.recordLoginSuccess();
        systemUserRepository.save(systemUser);

        String accessToken = jwtUtil.generateSystemAccessToken(
                systemUser.getId(),
                systemUser.getRole().name()
        );

        String rawRefreshToken = jwtUtil.generateRawRefreshToken();

        RefreshToken refreshToken = RefreshToken.builder()
                .systemUser(systemUser)     // systemUser thay vì user
                .tokenHash(jwtUtil.hashRefreshToken(rawRefreshToken))
                .deviceInfo(deviceInfo)
                .ipAddress(ipAddress)
                .expiresAt(Instant.now().plus(refreshTokenExpiryDays, ChronoUnit.DAYS))
                .build();
        refreshTokenRepository.save(refreshToken);

        return new LoginResponse(
                accessToken,
                rawRefreshToken,
                systemUser.getId(),
                systemUser.getFullName(),
                systemUser.getRole().name(),
                null    // Không có tenantId
        );
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        String hashedToken = jwtUtil.hashRefreshToken(rawRefreshToken);
        refreshTokenRepository.findByTokenHash(hashedToken)
                .ifPresent(token -> {
                    token.revoke();
                    refreshTokenRepository.save(token);
                });
    }
}
