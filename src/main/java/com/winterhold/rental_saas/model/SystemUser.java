package com.winterhold.rental_saas.model;


import com.winterhold.rental_saas.enums.system.SystemRole;
import com.winterhold.rental_saas.enums.system.SystemUserStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Duration;
import java.time.Instant;
import java.time.Instant;
import java.util.UUID;

/**
 * Tài khoản quản trị hệ thống SaaS — hoàn toàn tách biệt với {@code User} của tenant.
 * <p>
 * Phân quyền theo role:
 * <ul>
 *   <li>SUPER_ADMIN — toàn quyền: quản lý tenant, plan, system user</li>
 *   <li>SUPPORT     — xem thông tin tenant, hỗ trợ khách hàng, không sửa plan/billing</li>
 *   <li>FINANCE     — xem doanh thu, subscription, xuất báo cáo tài chính</li>
 * </ul>
 */
@Entity
@Table(
        name = "system_users",
        indexes = {
                @Index(name = "idx_system_users_email",  columnList = "email",  unique = true),
                @Index(name = "idx_system_users_status", columnList = "status")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SystemUser {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    // ----------------------------------------------------------------
    // Thông tin cá nhân
    // ----------------------------------------------------------------

    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    /**
     * BCrypt cost factor 12 — giống với {@code User} của tenant.
     * Không bao giờ log hoặc trả về raw.
     */
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "full_name", nullable = false, length = 200)
    private String fullName;

    @Column(name = "phone", length = 20)
    private String phone;

    // ----------------------------------------------------------------
    // Phân quyền
    // ----------------------------------------------------------------

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private SystemRole role;

    // ----------------------------------------------------------------
    // Trạng thái & bảo mật
    // ----------------------------------------------------------------

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private SystemUserStatus status = SystemUserStatus.ACTIVE;

    @Column(name = "last_login_at")
    private Instant lastLoginAt;

    /** Reset về 0 sau khi đăng nhập thành công. */
    @Column(name = "failed_login_count", nullable = false)
    @Builder.Default
    private Integer failedLoginCount = 0;

    /** Khóa tài khoản tạm thời sau N lần sai liên tiếp. */
    @Column(name = "locked_until")
    private Instant lockedUntil;

    // ----------------------------------------------------------------
    // Timestamps
    // ----------------------------------------------------------------

    @Column(name = "created_at", nullable = false, updatable = false,
            columnDefinition = "TIMESTAMPTZ DEFAULT NOW()")
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false,
            columnDefinition = "TIMESTAMPTZ DEFAULT NOW()")
    private Instant updatedAt;

    // ----------------------------------------------------------------
    // Lifecycle hooks
    // ----------------------------------------------------------------

    @PrePersist
    private void prePersist() {
        Instant now = Instant.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (status == null) status = SystemUserStatus.ACTIVE;
        if (failedLoginCount == null) failedLoginCount = 0;
    }

    @PreUpdate
    private void preUpdate() {
        updatedAt = Instant.now();
    }

    // ----------------------------------------------------------------
    // Business methods
    // ----------------------------------------------------------------

    public boolean isLocked() {
        return lockedUntil != null && lockedUntil.isAfter(Instant.now());
    }

    public void recordLoginSuccess() {
        this.lastLoginAt = Instant.now();
        this.failedLoginCount = 0;
        this.lockedUntil = null;
    }


    public void recordLoginFailure(int maxAttempts, int lockMinutes) {
        if (maxAttempts <= 0 || lockMinutes <= 0) {
            throw new IllegalArgumentException("Invalid config");
        }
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
