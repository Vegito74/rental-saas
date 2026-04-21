package com.winterhold.rental_saas.model;


import com.winterhold.rental_saas.enums.Gender;
import com.winterhold.rental_saas.enums.StatusActive;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Hồ sơ cá nhân khách thuê — người đại diện ký hợp đồng.
 *
 * Bảo mật:
 * - id_number_encrypted: CCCD mã hóa AES-256, KHÔNG log hoặc trả về raw
 * - id_card_front_url / id_card_back_url: presigned URL hết hạn sau 1h
 */
@Entity
@Table(
        name = "customers",
        indexes = {
                @Index(name = "idx_customers_tenant_status", columnList = "tenant_id,status"),
                @Index(name = "idx_customers_tenant_phone",  columnList = "tenant_id,phone")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false, foreignKey = @ForeignKey(name = "fk_customers_tenant"))
    private Tenant tenant;

    @Column(name = "full_name", nullable = false, length = 200)
    private String fullName;

    /**
     * CCCD mã hóa AES-256 — service layer phụ trách mã hóa/giải mã.
     */
    @Column(name = "id_number_encrypted", nullable = false, columnDefinition = "TEXT")
    private String idNumberEncrypted;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", length = 10)
    private Gender gender;

    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    @Column(name = "email", length = 255)
    private String email;

    @Column(name = "permanent_address", columnDefinition = "TEXT")
    private String permanentAddress;

    /**
     * Presigned URL hết hạn sau 1h — service tạo URL mới khi cần.
     */
    @Column(name = "id_card_front_url", columnDefinition = "TEXT")
    private String idCardFrontUrl;

    @Column(name = "id_card_back_url", columnDefinition = "TEXT")
    private String idCardBackUrl;

    @Column(name = "avatar_url", columnDefinition = "TEXT")
    private String avatarUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private StatusActive status = StatusActive.ACTIVE;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    /**
     * Soft delete.
     */
    @Column(name = "deleted_at")
    private Instant deletedAt;

    // ── Business helpers ──────────────────────────────────────────────────────

    public boolean isDeleted() {
        return deletedAt != null;
    }
}

