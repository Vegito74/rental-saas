package com.winterhold.rental_saas.model;


import com.winterhold.rental_saas.enums.RoomStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;

/**
 * Phòng trong một dãy trọ.
 * room_number phải unique trong cùng building (partial index WHERE deleted_at IS NULL).
 * Soft delete — không được xóa phòng đang có hợp đồng hiệu lực.
 */
@Entity
@Table(
        name = "rooms",
        indexes = {
                @Index(name = "idx_rooms_tenant_status",   columnList = "tenant_id,status"),
                @Index(name = "idx_rooms_building_status", columnList = "building_id,status"),
                @Index(name = "idx_rooms_deleted_at",      columnList = "deleted_at")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Room extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false, foreignKey = @ForeignKey(name = "fk_rooms_tenant"))
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "building_id", nullable = false, foreignKey = @ForeignKey(name = "fk_rooms_building"))
    private Building building;

    @Column(name = "room_number", nullable = false, length = 50)
    private String roomNumber;

    @Column(name = "floor")
    private Integer floor;

    /**
     * Diện tích m².
     */
    @Column(name = "area", precision = 6, scale = 2)
    private BigDecimal area;

    @Column(name = "max_occupants", nullable = false)
    @Builder.Default
    private Integer maxOccupants = 1;

    /**
     * Giá niêm yết. Giá hợp đồng thực tế nằm trong Contract.monthlyRent.
     */
    @Column(name = "base_price", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal basePrice = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private RoomStatus status = RoomStatus.VACANT;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * Soft delete — NULL nếu chưa xóa.
     */
    @Column(name = "deleted_at")
    private Instant deletedAt;

    // ── Business helpers ──────────────────────────────────────────────────────

    /* Check Deleted */
    public boolean isDeleted() {
        return deletedAt != null;
    }
    /* Kiểm tra phòng trống - Check room availability */
    public boolean isAvailable() {
        return status == RoomStatus.VACANT && !isDeleted();
    }

    public void softDelete() {
        this.deletedAt = Instant.now();
    }

}
