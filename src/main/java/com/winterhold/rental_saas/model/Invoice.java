package com.winterhold.rental_saas.model;

import com.winterhold.rental_saas.enums.InvoiceStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Hóa đơn hàng tháng — một phòng một tháng chỉ có một hóa đơn.
 *
 * electricity_usage = electricity_end - electricity_start (computed column trong DB).
 * remaining_amount cập nhật sau mỗi lần ghi nhận thanh toán.
 *
 * Ràng buộc:
 * - UNIQUE (contract_id, billing_month, billing_year)
 * - electricity_end >= electricity_start
 * - paid_amount <= total_amount
 */
@Entity
@Table(
        name = "invoices",
        indexes = {
                @Index(name = "idx_invoices_number",          columnList = "invoice_number", unique = true),
                @Index(name = "idx_invoices_contract_period", columnList = "contract_id,billing_month,billing_year", unique = true),
                @Index(name = "idx_invoices_tenant_status",   columnList = "tenant_id,status"),
                @Index(name = "idx_invoices_due_date",        columnList = "due_date,status"),
                @Index(name = "idx_invoices_room",            columnList = "room_id")
        }
)
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Invoice extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false, foreignKey = @ForeignKey(name = "fk_invoices_tenant"))
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contract_id", nullable = false, foreignKey = @ForeignKey(name = "fk_invoices_contract"))
    private Contract contract;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false, foreignKey = @ForeignKey(name = "fk_invoices_room"))
    private Room room;

    @Column(name = "invoice_number", nullable = false, length = 50)
    private String invoiceNumber;

    @Column(name = "billing_month", nullable = false)
    private Integer billingMonth;

    @Column(name = "billing_year", nullable = false)
    private Integer billingYear;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "paid_amount", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal paidAmount = BigDecimal.ZERO;

    /**
     * = total_amount - paid_amount. Cập nhật sau mỗi lần ghi nhận thanh toán.
     */
    @Column(name = "remaining_amount", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal remainingAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private InvoiceStatus status = InvoiceStatus.UNPAID;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "electricity_start", precision = 10, scale = 2)
    private BigDecimal electricityStart;

    @Column(name = "electricity_end", precision = 10, scale = 2)
    private BigDecimal electricityEnd;

    /**
     * Computed column (GENERATED ALWAYS AS) trong DB.
     * Chỉ đọc trong Java — không set trực tiếp.
     */
    @Column(name = "electricity_usage", precision = 10, scale = 2,
            insertable = false, updatable = false)
    private BigDecimal electricityUsage;

    @Column(name = "occupant_count", nullable = false)
    @Builder.Default
    private Integer occupantCount = 1;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false, foreignKey = @ForeignKey(name = "fk_invoices_created_by"))
    private User createdBy;

    // ── Business helpers ──────────────────────────────────────────────────────

    /* Check trạng thái đã thanh toán */
    public boolean isPaid() {
        return status == InvoiceStatus.PAID;
    }

    /* Check trạng thái quán hạn*/
    public boolean isOverdue() {
        if (status == InvoiceStatus.OVERDUE) return true;
        return dueDate != null
                && status == InvoiceStatus.UNPAID
                && LocalDate.now().isAfter(dueDate);
    }

    /* Update status Auto */
    public void updateStatus() {
        if (remainingAmount.compareTo(BigDecimal.ZERO) == 0) {
            status = InvoiceStatus.PAID;
        } else if (isOverdue()) {
            status = InvoiceStatus.OVERDUE;
        } else {
            status = InvoiceStatus.PARTIAL;
        }
    }

    /* Tính toán số tiền phải trả*/
    public void recalculateRemaining() {
        if (totalAmount == null || paidAmount == null) {
            throw new IllegalStateException("Amounts must not be null");
        }

        this.remainingAmount = totalAmount.subtract(paidAmount);

        if (this.remainingAmount.signum() < 0) {
            this.remainingAmount = BigDecimal.ZERO;
        }
    }


}
