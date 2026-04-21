package com.winterhold.rental_saas.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.UUID;


/**
 * Gói dịch vụ SaaS.
 * Giá trị -1 ở max_* = không giới hạn.
 */
@Entity
@Table(
        name = "plans",
        /* Tối ưu tăng tốc query*/
        indexes = {
                @Index(name = "idx_plans_name", columnList = "name", unique = true)
        }
)
@EntityListeners(AuditingEntityListener.class)
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Plan {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * Giới hạn số dãy trọ. -1 = unlimited.
     */
    @Column(name = "max_buildings", nullable = false)
    @Builder.Default
    private Integer maxBuildings = 1;

    /**
     * Giới hạn số phòng. -1 = unlimited.
     */
    @Column(name = "max_rooms", nullable = false)
    @Builder.Default
    private Integer maxRooms = 20;

    /**
     * Giới hạn số nhân viên. -1 = unlimited.
     */
    @Column(name = "max_staff", nullable = false)
    @Builder.Default
    private Integer maxStaff = 1;

    @Column(name = "price_monthly", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal priceMonthly = BigDecimal.ZERO;

    @Column(name = "price_yearly", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal priceYearly = BigDecimal.ZERO;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    // ── Business helpers - Xử lý cho gói không giới hạn dữ liệu ────────────────
    public static final int UNLIMITED_BUILDINGS = -1;
    public static final int UNLIMITED_ROOM = -1;
    public static final int  UNLIMITED_STAFF= -1;

    public boolean isUnlimitedBuildings() {
        return maxStaff == UNLIMITED_BUILDINGS;
    }

    public boolean isUnlimitedRooms() {
        return maxRooms == UNLIMITED_ROOM;
    }

    public boolean isUnlimitedStaff() {
        return maxStaff == UNLIMITED_STAFF;
    }
}

