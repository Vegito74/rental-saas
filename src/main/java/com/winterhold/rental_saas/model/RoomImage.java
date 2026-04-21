package com.winterhold.rental_saas.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.UUID;

/**
 * Ảnh phòng, lưu trữ trên Cloudflare R2.
 * URL là presigned URL, hết hạn sau 1 giờ.
 */
@Entity
@Table(
        name = "room_images",
        indexes = {
                @Index(name = "idx_room_images_room_id", columnList = "room_id")
        }
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomImage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false, foreignKey = @ForeignKey(name = "fk_room_images_tenant"))
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false, foreignKey = @ForeignKey(name = "fk_room_images_room"))
    private Room room;

    /**
     * Đường dẫn file trên Cloudflare R2 (không lưu presigned URL).
     */
    @Column(name = "url", nullable = false, columnDefinition = "TEXT")
    private String url;

    /**
     * TRUE = ảnh đại diện hiển thị trong danh sách phòng.
     */
    @Column(name = "is_primary", nullable = false)
    @Builder.Default
    private Boolean isPrimary = false;

    @Column(name = "sort_order", nullable = false)
    @Builder.Default
    private Integer sortOrder = 0;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
