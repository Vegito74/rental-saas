package com.winterhold.rental_saas.security;

import com.winterhold.rental_saas.enums.system.TokenType;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtUtil {

    private final JwtProperties jwtProperties;

    // ----------------------------------------------------------------
    // Secret Key
    // Tạo 1 lần, dùng lại — không new Key() mỗi lần gọi
    // ----------------------------------------------------------------

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(
                jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8)
        );
    }

    // ----------------------------------------------------------------
    // Generate Access Token — cho TENANT user
    // ----------------------------------------------------------------

    /**
     * Tạo access token cho chủ trọ / nhân viên.
     *
     * Claims trong token:
     * - sub      : userId
     * - tenantId : tenant mà user thuộc về
     * - role     : OWNER hoặc STAFF
     * - type     : TENANT — dùng để phân biệt với SYSTEM token
     * - iat      : thời điểm tạo
     * - exp      : thời điểm hết hạn (15 phút)
     */
    public String generateTenantAccessToken(UUID userId, UUID tenantId, String role) {
        Instant now = Instant.now();
        Instant expiry = now.plusMillis(jwtProperties.getAccessTokenExpiryMs());

        return Jwts.builder()
                .subject(userId.toString())
                .claim("tenantId", tenantId.toString())
                .claim("role", role)
                .claim("type", TokenType.TENANT.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(getSigningKey())
                .compact();
    }

    // ----------------------------------------------------------------
    // Generate Access Token — cho SYSTEM admin
    // ----------------------------------------------------------------

    /**
     * Tạo access token cho system admin.
     *
     * Không có tenantId trong token vì system admin
     * không thuộc về tenant nào.
     */
    public String generateSystemAccessToken(UUID systemUserId, UUID tenantId, String role) {
        Instant now = Instant.now();
        Instant expiry = now.plusMillis(jwtProperties.getAccessTokenExpiryMs());

        return Jwts.builder()
                .subject(systemUserId.toString())
                .claim("tenantId", tenantId.toString())
                .claim("role", role)
                .claim("type", TokenType.SYSTEM.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(getSigningKey())
                .compact();
    }

    // ----------------------------------------------------------------
    // Generate Refresh Token
    // Refresh token KHÔNG chứa role/tenantId — chỉ dùng để
    // lấy access token mới, thông tin thật lấy từ DB
    // ----------------------------------------------------------------

    /**
     * Tạo raw refresh token — chuỗi random UUID dạng string.
     *
     * Lý do không dùng JWT cho refresh token:
     * - Refresh token cần lưu DB để có thể revoke
     * - Đã lưu DB rồi thì không cần encode claims vào token
     * - Dùng UUID random đơn giản, an toàn, không thể đoán
     *
     * Flow:
     * 1. Generate raw token này
     * 2. SHA-256 hash → lưu vào DB (refresh_tokens.token_hash)
     * 3. Trả raw token về cho client
     * 4. Client gửi raw token lên → server hash lại → so sánh với DB
     */
    public String generateRawRefreshToken() {
        return UUID.randomUUID().toString() + UUID.randomUUID().toString();
    }

    // ----------------------------------------------------------------
    // Validate Token
    // ----------------------------------------------------------------

    /**
     * Validate JWT — trả về true nếu hợp lệ.
     *
     * Các trường hợp không hợp lệ:
     * - Sai chữ ký (bị giả mạo)
     * - Hết hạn (expired)
     * - Sai format (malformed)
     * - Bị blacklist (không check ở đây — check ở tầng service)
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.warn("JWT expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.warn("JWT unsupported: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.warn("JWT malformed: {}", e.getMessage());
        } catch (SecurityException e) {
            log.warn("JWT signature invalid: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.warn("JWT empty: {}", e.getMessage());
        }
        return false;
    }

    // ----------------------------------------------------------------
    // Parse Token → TokenClaims
    // ----------------------------------------------------------------

    /**
     * Parse JWT thành công → trả về TokenClaims.
     *
     * Gọi hàm này SAU KHI đã validate — không gọi trực tiếp
     * vì sẽ throw exception nếu token không hợp lệ.
     */
    public TokenClaims parseToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        String typeStr = claims.get("type", String.class);
        TokenType tokenType = TokenType.valueOf(typeStr);

        String tenantIdStr = claims.get("tenantId", String.class);

        return new TokenClaims(
                UUID.fromString(claims.getSubject()),
                tenantIdStr != null ? UUID.fromString(tenantIdStr) : null,
                claims.get("role", String.class),
                tokenType
        );
    }

    // ----------------------------------------------------------------
    // Extract token từ Authorization header
    // ----------------------------------------------------------------

    /**
     * Extract raw token từ header "Authorization: Bearer <token>".
     * Trả về null nếu header không đúng format.
     */
    public String extractFromHeader(String authorizationHeader) {
        if (authorizationHeader != null
                && authorizationHeader.startsWith("Bearer ")) {
            return authorizationHeader.substring(7);
        }
        return null;
    }

    // ----------------------------------------------------------------
    // Hash refresh token — lưu vào DB
    // ----------------------------------------------------------------

    /**
     * SHA-256 hash raw refresh token trước khi lưu DB.
     * Client giữ raw token, DB chỉ lưu hash.
     */
    public String hashRefreshToken(String rawToken) {
        try {
            java.security.MessageDigest digest =
                    java.security.MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
