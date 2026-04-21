package com.winterhold.rental_saas.model;

import com.winterhold.rental_saas.enums.ContractStatus;
import com.winterhold.rental_saas.enums.DepositStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Hợp đồng thuê phòng — trung tâm liên kết giữa khách thuê, phòng và hóa đơn.
 *
 * Số hợp đồng tự động tạo theo format: HD-YYYY-NNN (service layer phụ trách).
 * payment_day: ngày thanh toán hàng tháng (1–28).
 * monthly_rent: giá theo HĐ, có thể khác base_price của phòng.
 */
@Entity
@Table(
        name = "contracts",
        indexes = {
                @Index(name = "idx_contracts_number",        columnList = "contract_number", unique = true),
                @Index(name = "idx_contracts_tenant_status", columnList = "tenant_id,status"),
                @Index(name = "idx_contracts_room_status",   columnList = "room_id,status"),
                @Index(name = "idx_contracts_customer",      columnList = "customer_id"),
                @Index(name = "idx_contracts_end_date",      columnList = "end_date")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Contract extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false, foreignKey = @ForeignKey(name = "fk_contracts_tenant"))
    private Tenant tenant;

    @Column(name = "contract_number", nullable = false, length = 50)
    private String contractNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false, foreignKey = @ForeignKey(name = "fk_contracts_room"))
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false, foreignKey = @ForeignKey(name = "fk_contracts_customer"))
    private Customer customer;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    /**
     * Giá thuê theo hợp đồng — có thể khác Room.basePrice.
     */
    @Column(name = "monthly_rent", nullable = false, precision = 12, scale = 2)
    private BigDecimal monthlyRent;

    @Column(name = "deposit_amount", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal depositAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "deposit_status", nullable = false, length = 20)
    @Builder.Default
    private DepositStatus depositStatus = DepositStatus.HELD;

    /**
     * Ngày thanh toán hàng tháng (1–28).
     */
    @Column(name = "payment_day", nullable = false)
    @Builder.Default
    private Integer paymentDay = 5;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private ContractStatus status = ContractStatus.ACTIVE;

    @Column(name = "checkout_requested_at")
    private Instant checkoutRequestedAt;

    @Column(name = "checkout_expected_date")
    private LocalDate checkoutExpectedDate;

    @Column(name = "checkout_actual_date")
    private LocalDate checkoutActualDate;

    /**
     * URL file hợp đồng scan (Cloudflare R2).
     */
    @Column(name = "contract_file_url", columnDefinition = "TEXT")
    private String contractFileUrl;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false, foreignKey = @ForeignKey(name = "fk_contracts_created_by"))
    private User createdBy;

    // ── Business helpers ──────────────────────────────────────────────────────

    public boolean isActive() {
        return status == ContractStatus.ACTIVE;
    }

    public boolean isExpired() {
        return LocalDate.now().isAfter(endDate);
    }
}
