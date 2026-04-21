package com.winterhold.rental_saas.model;

import com.winterhold.rental_saas.enums.TenantStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;
import java.util.UUID;
/**
 * Chủ trọ đăng ký sử dụng hệ thống SaaS.
 * Đây là đơn vị cô lập dữ liệu (multi-tenancy: shared schema + tenant_id).
 */
@Entity
@Table(
        name = "tenants",
        /* Tối ưu tăng tốc query*/
        indexes = {
                @Index(name = "idx_tenants_email",  columnList = "email"),
                @Index(name = "idx_tenants_status", columnList = "status"),
                @Index(name = "idx_tenants_status_email", columnList = "status, email")
        }
)
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tenant extends BaseEntity {

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "email", nullable = false, length = 255, unique = true)
    private String email;

    @Column(name = "phone", length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private TenantStatus status = TenantStatus.ACTIVE;

    // ── Relationships ────────────────────────────────────────────────────────

    // Không map ngược để tránh load toàn bộ data.
    // Dùng Repository với điều kiện tenant_id khi cần.

}


