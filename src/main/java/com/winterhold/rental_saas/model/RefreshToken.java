package com.winterhold.rental_saas.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "refresh_tokens",
        indexes = {
                @Index(name = "idx_refresh_tokens_hash",        columnList = "token_hash",      unique = true),
                @Index(name = "idx_refresh_tokens_user",        columnList = "user_id"),
                @Index(name = "idx_refresh_tokens_system_user", columnList = "system_user_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshToken {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    // ----------------------------------------------------------------
    // Chủ sở hữu token — chỉ 1 trong 2 có giá trị
    // ----------------------------------------------------------------

    /**
     * Tenant user sở hữu token.
     * Null nếu là system admin token.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    /**
     * System admin sở hữu token.
     * Null nếu là tenant user token.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "system_user_id")
    private SystemUser systemUser;

    // ----------------------------------------------------------------
    // Token data
    // ----------------------------------------------------------------

    /**
     * SHA-256 hash của token thật.
     * Không bao giờ lưu raw token — nếu DB bị leak token vẫn vô dụng.
     */
    @Column(name = "token_hash", nullable = false, length = 255)
    private String tokenHash;

    /** Tên thiết bị / trình duyệt — hiển thị danh sách phiên đăng nhập. */
    @Column(name = "device_info", columnDefinition = "TEXT")
    private String deviceInfo;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    // ----------------------------------------------------------------
    // Lifecycle
    // ----------------------------------------------------------------

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    /**
     * NULL = token còn hiệu lực.
     * Có giá trị = đã bị thu hồi (logout / logout-all).
     */
    @Column(name = "revoked_at")
    private Instant revokedAt;

    /**
     * Thời điểm token này bị thay thế bởi token mới (rotate).
     * Nếu token cũ đã rotate mà vẫn được dùng lại
     * → nghi ngờ bị đánh cắp → revoke toàn bộ session.
     */
    @Column(name = "rotated_at")
    private Instant rotatedAt;

    @Column(name = "created_at", nullable = false, updatable = false,
            columnDefinition = "TIMESTAMPTZ DEFAULT NOW()")
    private Instant createdAt;

    @PrePersist
    private void prePersist() {
        if (createdAt == null) createdAt = Instant.now();
    }

    // ----------------------------------------------------------------
    // Business methods
    // ----------------------------------------------------------------

    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }

    public boolean isRevoked() {
        return revokedAt != null;
    }

    public boolean isRotated() {
        return rotatedAt != null;
    }

    /** Token hợp lệ khi chưa hết hạn, chưa revoke, chưa rotate. */
    public boolean isValid() {
        return !isExpired() && !isRevoked() && !isRotated();
    }

    public void revoke() {
        this.revokedAt = Instant.now();
    }

    public void markRotated() {
        this.rotatedAt = Instant.now();
    }

    public boolean isOwnedByUser() {
        return user != null;
    }

    public boolean isOwnedBySystemUser() {
        return systemUser != null;
    }
}
