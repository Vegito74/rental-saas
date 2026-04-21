package com.winterhold.rental_saas.model;

import com.winterhold.rental_saas.enums.InvoiceItemsStatus;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Chi tiết khoản mục hóa đơn.
 *
 * QUAN TRỌNG: unit_price là snapshot đơn giá tại thời điểm tạo hóa đơn.
 * Không thay đổi dù BuildingSettings thay đổi về sau.
 *
 * amount = ROUND(quantity * unit_price, 2) — được validate ở service layer.
 */
@Entity
@Table(
        name = "invoice_items",
        indexes = {
                @Index(name = "idx_invoice_items_invoice", columnList = "invoice_id")
        }
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvoiceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false, foreignKey = @ForeignKey(name = "fk_invoice_items_tenant"))
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invoice_id", nullable = false, foreignKey = @ForeignKey(name = "fk_invoice_items_invoice"))
    private Invoice invoice;

    @Enumerated(EnumType.STRING)
    @Column(name = "item_type", nullable = false, length = 30)
    private InvoiceItemsStatus itemType;

    @Column(name = "item_name", nullable = false, length = 200)
    private String itemName;

    @Column(name = "quantity", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal quantity = BigDecimal.ONE;

    /**
     * Snapshot đơn giá — không thay đổi sau khi tạo.
     */
    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal unitPrice = BigDecimal.ZERO;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal amount = BigDecimal.ZERO;

    @Column(name = "sort_order", nullable = false)
    @Builder.Default
    private Integer sortOrder = 0;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    // ── Business helpers ──────────────────────────────────────────────────────

    /**
     * Tính amount = ROUND(quantity * unit_price, 2).
     * Gọi trước khi persist.
     */
    public void calculateAmount() {
        if (quantity == null || unitPrice == null) {
            throw new IllegalStateException("Quantity and unitPrice must not be null");
        }

        if (quantity.signum() < 0 || unitPrice.signum() < 0) {
            throw new IllegalArgumentException("Quantity and price must be >= 0");
        }

        this.amount = quantity.multiply(unitPrice)
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }


}
