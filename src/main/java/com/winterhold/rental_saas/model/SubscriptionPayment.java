package com.winterhold.rental_saas.model;

import com.vladmihalcea.hibernate.type.json.JsonBinaryType;
import com.winterhold.rental_saas.enums.BillingCycle;
import com.winterhold.rental_saas.enums.system.SubscriptionPaymentMethod;
import com.winterhold.rental_saas.enums.system.SubscriptionPaymentStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(
        name = "subscription_payments",
        indexes = {
                @Index(name = "idx_sub_payments_tenant",      columnList = "tenant_id, created_at DESC"),
                @Index(name = "idx_sub_payments_sub",         columnList = "subscription_id"),
                @Index(name = "idx_sub_payments_status",      columnList = "status"),
                @Index(name = "idx_sub_payments_transaction", columnList = "transaction_code")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubscriptionPayment {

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

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subscription_id", nullable = false)
    private Subscription subscription;

    // ----------------------------------------------------------------
    // Thông tin thanh toán
    // ----------------------------------------------------------------

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "currency", nullable = false, length = 10)
    @Builder.Default
    private String currency = "VND";

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 30)
    private SubscriptionPaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private SubscriptionPaymentStatus status = SubscriptionPaymentStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "billing_cycle", nullable = false, length = 10)
    private BillingCycle billingCycle;

    // ----------------------------------------------------------------
    // Kỳ thanh toán
    // ----------------------------------------------------------------

    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    // ----------------------------------------------------------------
    // Thông tin giao dịch
    // ----------------------------------------------------------------

    /** Mã giao dịch từ cổng thanh toán hoặc số tham chiếu chuyển khoản. */
    @Column(name = "transaction_code", length = 100)
    private String transactionCode;

    /**
     * Raw response từ cổng thanh toán (MoMo, VNPay, ZaloPay...).
     * Lưu toàn bộ để đối soát khi có tranh chấp.
     */
    @Type(JsonBinaryType.class)
    @Column(name = "gateway_response", columnDefinition = "jsonb")
    private Map<String, Object> gatewayResponse;

    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    // ----------------------------------------------------------------
    // Xác nhận thủ công (chuyển khoản)
    // ----------------------------------------------------------------

    /**
     * System admin xác nhận thanh toán.
     * NULL nếu tự động xác nhận qua payment gateway.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "confirmed_by")
    private SystemUser confirmedBy;

    @Column(name = "confirmed_at")
    private Instant confirmedAt;

    // ----------------------------------------------------------------
    // Timestamps
    // ----------------------------------------------------------------

    @Column(name = "created_at", nullable = false, updatable = false,
            columnDefinition = "TIMESTAMPTZ DEFAULT NOW()")
    private Instant createdAt;

    @PrePersist
    private void prePersist() {
        if (createdAt == null) createdAt = Instant.now();
        if (status == null) status = SubscriptionPaymentStatus.PENDING;
        if (currency == null) currency = "VND";
    }

    // ----------------------------------------------------------------
    // Business methods
    // ----------------------------------------------------------------

    public void confirm(SystemUser admin) {
        this.status = SubscriptionPaymentStatus.SUCCESS;
        this.confirmedBy = admin;
        this.confirmedAt = Instant.now();
    }

    public void markFailed() {
        this.status = SubscriptionPaymentStatus.FAILED;
    }

    public void refund() {
        this.status = SubscriptionPaymentStatus.REFUNDED;
    }

    public boolean isPending() {
        return status == SubscriptionPaymentStatus.PENDING;
    }

    public boolean isSuccess() {
        return status == SubscriptionPaymentStatus.SUCCESS;
    }
}
