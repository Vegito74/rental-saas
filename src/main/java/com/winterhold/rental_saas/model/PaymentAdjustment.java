package com.winterhold.rental_saas.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Bút toán điều chỉnh thanh toán.
 * Không bao giờ xóa/sửa giao dịch gốc — tạo bản ghi bù trừ tại đây.
 * Chỉ OWNER được phép tạo.
 */
@Entity
@Table(
        name = "payment_adjustments",
        indexes = {
                @Index(name = "idx_payment_adj_payment", columnList = "payment_id"),
                @Index(name = "idx_payment_adj_invoice", columnList = "invoice_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentAdjustment {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    // ----------------------------------------------------------------
    // Multi-tenancy
    // ----------------------------------------------------------------

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    // ----------------------------------------------------------------
    // Quan hệ
    // ----------------------------------------------------------------

    /**
     * Thanh toán gốc bị điều chỉnh.
     * Sau khi tạo PaymentAdjustment, trường {@code Payment.isActive} được set FALSE.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;

    /**
     * Hóa đơn liên quan — dùng để cập nhật lại paid_amount / remaining_amount.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    // ----------------------------------------------------------------
    // Dữ liệu điều chỉnh
    // ----------------------------------------------------------------

    /**
     * Số tiền điều chỉnh:
     * <ul>
     *   <li>Âm  (-) → giảm số tiền đã thanh toán</li>
     *   <li>Dương (+) → tăng số tiền đã thanh toán</li>
     * </ul>
     */
    @Column(name = "adjustment_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal adjustmentAmount;

    /** Lý do bắt buộc — audit trail. */
    @Column(name = "reason", nullable = false, columnDefinition = "TEXT")
    private String reason;

    // ----------------------------------------------------------------
    // Audit
    // ----------------------------------------------------------------

    /** Người thực hiện điều chỉnh — chỉ OWNER. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "adjusted_by", nullable = false)
    private User adjustedBy;

    @Column(name = "created_at", nullable = false, updatable = false,
            columnDefinition = "TIMESTAMPTZ DEFAULT NOW()")
    private Instant createdAt;

    @PrePersist
    private void prePersist() {
        if (createdAt == null) createdAt = Instant.now();
    }
}
