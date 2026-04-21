package com.winterhold.rental_saas.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Đơn giá điện, nước, dịch vụ theo từng dãy trọ.
 * Lưu lịch sử để tính đúng hóa đơn theo từng thời điểm (append-only).
 *
 * Để lấy đơn giá áp dụng tại một thời điểm, query theo:
 *   WHERE building_id = ? AND effective_from <= :date ORDER BY effective_from DESC LIMIT 1
 */
@Entity
@Table(
        name = "building_settings",
        indexes = {
                @Index(name = "idx_building_settings_building_date",
                        columnList = "building_id,effective_from DESC")
        }
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BuildingSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false, foreignKey = @ForeignKey(name = "fk_bsettings_tenant"))
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "building_id", nullable = false, foreignKey = @ForeignKey(name = "fk_bsettings_building"))
    private Building building;

    /**
     * VNĐ/kWh
     */
    @Column(name = "electricity_price", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal electricityPrice = BigDecimal.ZERO;

    /**
     * VNĐ/người/tháng
     */
    @Column(name = "water_price_per_person", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal waterPricePerPerson = BigDecimal.ZERO;

    /**
     * VNĐ/phòng/tháng
     */
    @Column(name = "internet_price", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal internetPrice = BigDecimal.ZERO;

    /**
     * VNĐ/xe/tháng
     */
    @Column(name = "parking_price_per_vehicle", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal parkingPricePerVehicle = BigDecimal.ZERO;

    /**
     * Ngày bắt đầu áp dụng đơn giá này.
     */
    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;
}
