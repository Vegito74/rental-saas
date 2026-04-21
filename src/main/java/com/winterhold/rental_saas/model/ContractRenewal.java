package com.winterhold.rental_saas.model;


import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Lịch sử gia hạn hợp đồng — một HĐ có thể gia hạn nhiều lần.
 * Append-only: không cập nhật sau khi tạo.
 */
@Entity
@Table(
        name = "contract_renewals",
        indexes = {
                @Index(name = "idx_contract_renewals_contract", columnList = "contract_id")
        }
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContractRenewal {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false, foreignKey = @ForeignKey(name = "fk_renewals_tenant"))
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contract_id", nullable = false, foreignKey = @ForeignKey(name = "fk_renewals_contract"))
    private Contract contract;

    @Column(name = "old_end_date", nullable = false)
    private LocalDate oldEndDate;

    @Column(name = "new_end_date", nullable = false)
    private LocalDate newEndDate;

    @Column(name = "old_monthly_rent", nullable = false, precision = 12, scale = 2)
    private BigDecimal oldMonthlyRent;

    @Column(name = "new_monthly_rent", nullable = false, precision = 12, scale = 2)
    private BigDecimal newMonthlyRent;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "renewed_by", nullable = false, foreignKey = @ForeignKey(name = "fk_renewals_renewed_by"))
    private User renewedBy;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
