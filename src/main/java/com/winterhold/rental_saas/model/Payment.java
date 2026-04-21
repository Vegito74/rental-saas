package com.winterhold.rental_saas.model;

import com.winterhold.rental_saas.enums.PaymentType;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Ghi nhận từng lần thanh toán — KHÔNG BAO GIỜ xóa.
 *
 * Nếu cần điều chỉnh: tạo PaymentAdjustment và set is_active = FALSE.
 * is_active = FALSE: đã bị bù trừ bởi PaymentAdjustment.
 */
@Entity
@Table(
        name = "payments",
        indexes = {
                @Index(name = "idx_payments_invoice",     columnList = "invoice_id"),
                @Index(name = "idx_payments_tenant_date", columnList = "tenant_id,payment_date")
        }
)

@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false, foreignKey = @ForeignKey(name = "fk_payments_tenant"))
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invoice_id", nullable = false, foreignKey = @ForeignKey(name = "fk_payments_invoice"))
    private Invoice invoice;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 20)
    private PaymentType paymentMethod;

    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;

    /**
     * Mã tham chiếu giao dịch ngân hàng / QR.
     */
    @Column(name = "reference_code", length = 100)
    private String referenceCode;

    /**
     * URL biên lai (Cloudflare R2).
     */
    @Column(name = "receipt_url", columnDefinition = "TEXT")
    private String receiptUrl;

    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    /**
     * FALSE = đã bị bù trừ bởi PaymentAdjustment.
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recorded_by", nullable = false, foreignKey = @ForeignKey(name = "fk_payments_recorded_by"))
    private User recordedBy;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

}
