package com.winterhold.rental_saas.service;

import com.winterhold.rental_saas.dto.request.auth.LoginRequest;
import com.winterhold.rental_saas.dto.response.auth.LoginResponse;
import com.winterhold.rental_saas.dto.response.auth.TokenResponse;
import com.winterhold.rental_saas.enums.UserStatus;
import com.winterhold.rental_saas.exception.AppException;
import com.winterhold.rental_saas.exception.ErrorCode;
import com.winterhold.rental_saas.model.RefreshToken;
import com.winterhold.rental_saas.model.User;
import com.winterhold.rental_saas.repository.RefreshTokenRepository;
import com.winterhold.rental_saas.repository.UserRepository;
import com.winterhold.rental_saas.security.JwtUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuditLogService  auditLogService;

    @Value("${app.jwt.refresh-token-expiry-days}")
    private int refreshTokenExpiryDays;

    // Số lần sai tối đa trước khi lock
    private static final int MAX_FAILED_ATTEMPTS = 5;
    // Thời gian lock (phút)
    private static final int LOCK_DURATION_MINUTES = 15;

    // ----------------------------------------------------------------
    // Login
    // ----------------------------------------------------------------

    @Transactional
    public LoginResponse login(LoginRequest request, String ipAddress, String deviceInfo) {

        // 1. Tìm user theo mail
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_CREDENTIALS));

        // 2. Check tài khoản có bị khoá không
        if (user.isLocked()) {
            throw new AppException(ErrorCode.ACCOUNT_LOCKED);
        }

        // 3. Check trạng thái tài khoản
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new AppException(ErrorCode.ACCOUNT_INACTIVE);
        }

        // 4.Verify password
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())){
            // Tăng failed count - có thể dẫn đến lock
            handleLoginFailure(user);
            throw new AppException(ErrorCode.INVALID_CREDENTIALS);
        }

        // 5. Login thành công - reset failed count
        user.recordLoginSuccess();
        userRepository.save(user);

        // 6. Generate tokens
        String accessToken = jwtUtil.generateTenantAccessToken(
                user.getId(),
                user.getTenant().getId(),
                user.getRole().name()
        );

        String rawRefreshToken = jwtUtil.generateRawRefreshToken();;
        String hashedRefreshToken = jwtUtil.hashRefreshToken(rawRefreshToken);

        // 7. Lưu refresh token vào DB
        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .tokenHash(hashedRefreshToken)
                .deviceInfo(deviceInfo)
                .ipAddress(ipAddress)
                .expiresAt(Instant.now().plus(refreshTokenExpiryDays, ChronoUnit.DAYS))
                .build();
        refreshTokenRepository.save(refreshToken);

        // 8. Ghi audit log
        auditLogService.log(
                user.getTenant().getId(),
                user.getId(),
                "LOGIN",
                "User",
                user.getId(),
                ipAddress
        );
        return new LoginResponse(
                accessToken,
                rawRefreshToken,    // Trả raw token về client
                user.getId(),
                user.getFullName(),
                user.getRole().name(),
                user.getTenant().getId()
        );
    }
// ----------------------------------------------------------------
    // Refresh Token
    // ----------------------------------------------------------------

    @Transactional
    public TokenResponse refresh(String rawRefreshToken, String ipAddress) {

        // 1. Hash token nhận được → tìm trong DB
        String hashedToken = jwtUtil.hashRefreshToken(rawRefreshToken);

        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHash(hashedToken)
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_REFRESH_TOKEN));

        // 2. Check token còn hợp lệ không
        if (!refreshToken.isValid()) {

            // Token đã rotate mà vẫn được dùng lại
            // → nghi ngờ bị đánh cắp → revoke toàn bộ session của user này
            if (refreshToken.isRotated()) {
                log.warn("Refresh token reuse detected for user: {}",
                        refreshToken.getUser().getId());
                revokeAllUserTokens(refreshToken.getUser().getId());
                throw new AppException(ErrorCode.TOKEN_REUSE_DETECTED);
            }

            throw new AppException(ErrorCode.INVALID_REFRESH_TOKEN);
        }

        User user = refreshToken.getUser();

        // 3. Check user vẫn còn active
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new AppException(ErrorCode.ACCOUNT_INACTIVE);
        }

        // 4. Rotate — đánh dấu token cũ đã dùng
        refreshToken.markRotated();
        refreshTokenRepository.save(refreshToken);

        // 5. Tạo token mới
        String newAccessToken = jwtUtil.generateTenantAccessToken(
                user.getId(),
                user.getTenant().getId(),
                user.getRole().name()
        );

        String newRawRefreshToken = jwtUtil.generateRawRefreshToken();
        String newHashedToken = jwtUtil.hashRefreshToken(newRawRefreshToken);

        // 6. Lưu refresh token mới
        RefreshToken newRefreshToken = RefreshToken.builder()
                .user(user)
                .tokenHash(newHashedToken)
                .deviceInfo(refreshToken.getDeviceInfo())   // Kế thừa device info
                .ipAddress(ipAddress)
                .expiresAt(Instant.now().plus(refreshTokenExpiryDays, ChronoUnit.DAYS))
                .build();
        refreshTokenRepository.save(newRefreshToken);

        return new TokenResponse(newAccessToken, newRawRefreshToken);
    }

    // ----------------------------------------------------------------
    // Logout — revoke token hiện tại
    // ----------------------------------------------------------------

    @Transactional
    public void logout(String rawRefreshToken, UUID userId, String ipAddress) {

        String hashedToken = jwtUtil.hashRefreshToken(rawRefreshToken);

        refreshTokenRepository.findByTokenHash(hashedToken)
                .ifPresent(token -> {
                    token.revoke();
                    refreshTokenRepository.save(token);
                });

        auditLogService.log(
                null, userId, "LOGOUT", "User", userId, ipAddress
        );
    }

    // ----------------------------------------------------------------
    // Logout All — revoke toàn bộ thiết bị
    // ----------------------------------------------------------------

    @Transactional
    public void logoutAll(UUID userId, String ipAddress) {
        revokeAllUserTokens(userId);

        auditLogService.log(
                null, userId, "LOGOUT", "User", userId, ipAddress
        );
    }
    // ----------------------------------------------------------------
    // Private helpers
    // ----------------------------------------------------------------

    private void handleLoginFailure(User user){
        user.recordUserLoginFailure(MAX_FAILED_ATTEMPTS, LOCK_DURATION_MINUTES);
        userRepository.save(user);
    }

    private void revokeAllUserTokens(UUID userId){
        List<RefreshToken> tokens = refreshTokenRepository
                .findAllActiveByUserId(userId, Instant.now());
        tokens.forEach(RefreshToken::revoke);
        refreshTokenRepository.saveAll(tokens);
    }
}
