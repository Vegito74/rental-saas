package com.winterhold.rental_saas.model;

import com.winterhold.rental_saas.enums.StatusActive;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * Dãy trọ thuộc về một Tenant.
 * Hỗ trợ soft delete qua deleted_at.
 */
@Entity
@Table(
        name = "buildings",
        indexes = {
                @Index(name = "idx_buildings_tenant_status", columnList = "tenant_id,status"),
                @Index(name = "idx_buildings_deleted_at",    columnList = "deleted_at")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Building extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false, foreignKey = @ForeignKey(name = "fk_buildings_tenant"))
    private Tenant tenant;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "address", nullable = false, columnDefinition = "TEXT")
    private String address;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private StatusActive status = StatusActive.ACTIVE;

    /**
     * Soft delete — NULL nếu chưa xóa.
     */
    @Column(name = "deleted_at")
    private Instant deletedAt;

    // ── Business helpers ──────────────────────────────────────────────────────

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public void softDelete() {
        this.deletedAt = Instant.now();
        this.status = StatusActive.INACTIVE;
    }

    public void restore() {
        this.deletedAt = null;
        this.status = StatusActive.ACTIVE;
    }
}
