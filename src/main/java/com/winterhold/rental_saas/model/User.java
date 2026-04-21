package com.winterhold.rental_saas.model;

import com.winterhold.rental_saas.enums.UserRole;
import com.winterhold.rental_saas.enums.UserStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;


/**
 * Tài khoản đăng nhập — chủ trọ (OWNER) hoặc nhân viên (STAFF).
 * Password lưu dưới dạng BCrypt hash, cost factor 12.
 * Khóa tạm thời sau 5 lần đăng nhập sai trong 15 phút.
 */
@Entity
@Table(
        name = "users",
        /* Tối ưu tăng tốc query*/
        indexes = {
                @Index(name = "idx_users_email",       columnList = "email", unique = true),
                @Index(name = "idx_users_tenant_role", columnList = "tenant_id,role"),
                @Index(name = "idx_users_status",      columnList = "status")
        }
)
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false, foreignKey = @ForeignKey(name = "fk_users_tenant"))
    private Tenant tenant;

    @Column(name = "email", nullable = false, length = 255)
    private String email;

    /**
     * BCrypt hash — không bao giờ trả về trong response DTO.
     */
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "full_name", nullable = false, length = 200)
    private String fullName;

    @Column(name = "phone", length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    @Builder.Default
    private UserRole role = UserRole.STAFF;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private UserStatus status = UserStatus.ACTIVE;

    @Column(name = "last_login_at")
    private Instant lastLoginAt;

    @Column(name = "failed_login_count", nullable = false)
    @Builder.Default
    private Integer failedLoginCount = 0;

    /**
     * Tài khoản bị khóa tạm thời đến thời điểm này.
     * NULL = không bị khóa.
     */
    @Column(name = "locked_until")
    private Instant lockedUntil;

    // ── Business helpers ──────────────────────────────────────────────────────

    /* Is the account locked? */
    public boolean isLocked() {
        return lockedUntil != null && Instant.now().isBefore(lockedUntil);
    }

    /* Check the system owner account */
    public boolean isOwner() {
        return role == UserRole.OWNER;
    }

    public void resetFailedLoginCount() {
        this.failedLoginCount = 0;
        this.lockedUntil = null;
    }
    public void recordLoginSuccess() {
        this.lastLoginAt = Instant.now();
        this.failedLoginCount = 0;
        this.lockedUntil = null;
    }
    public void recordUserLoginFailure(int maxAttempts, int lockMinutes) {
        // Nếu đang bị khóa → không xử lý
        if (isLocked()) {
            return;
        }
        this.failedLoginCount++;
        if (this.failedLoginCount >= maxAttempts) {
            this.lockedUntil = Instant.now()
                    .plus(Duration.ofMinutes(lockMinutes));
            this.failedLoginCount = 0; // reset sau khi lock
        }
    }
}
