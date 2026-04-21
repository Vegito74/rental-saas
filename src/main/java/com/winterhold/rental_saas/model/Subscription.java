package com.winterhold.rental_saas.model;

import com.winterhold.rental_saas.enums.BillingCycle;
import com.winterhold.rental_saas.enums.SubscriptionStatus;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.UUID;


/**
 * Gói dịch vụ đang dùng của từng chủ trọ (Tenant).
 * Dùng expires_at để kiểm tra chế độ read-only khi hết hạn.
 */
@Entity
@Table(
        name = "subscriptions",
        /* Tối ưu tăng tốc query*/
        indexes = {
                @Index(name = "idx_subscriptions_tenant_id",  columnList = "tenant_id"),
                @Index(name = "idx_subscriptions_status",     columnList = "status"),
                @Index(name = "idx_subscriptions_expires_at", columnList = "expires_at")
        }
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false, foreignKey = @ForeignKey(name = "fk_subscriptions_tenant"))
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_id", nullable = false, foreignKey = @ForeignKey(name = "fk_subscriptions_plan"))
    private Plan plan;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private SubscriptionStatus status = SubscriptionStatus.TRIAL;

    @Enumerated(EnumType.STRING)
    @Column(name = "billing_cycle", nullable = false, length = 10)
    @Builder.Default
    private BillingCycle billingCycle = BillingCycle.MONTHLY;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "trial_ends_at")
    private Instant trialEndsAt;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // ── Business helpers ──────────────────────────────────────────────────────

    /* Hết hạn - Check if the subscription has expired*/
    public boolean isExpired() {
        return expiresAt != null && Instant.now().isAfter(expiresAt);
    }
    /* Còn hiệu lực - Check whether the subscription is still valid to use or not*/
    public boolean isActive() {
        return status == SubscriptionStatus.ACTIVE && !isExpired();
    }


}
