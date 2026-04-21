package com.winterhold.rental_saas.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Danh sách người ở trong phòng.
 * Dùng để tính tiền nước theo đầu người.
 * is_representative = TRUE: người đại diện ký hợp đồng.
 * moved_out_at = NULL: vẫn đang ở.
 */
@Entity
@Table(
        name = "room_members",
        indexes = {
                @Index(name = "idx_room_members_contract_id",  columnList = "contract_id"),
                @Index(name = "idx_room_members_room_active",  columnList = "room_id,moved_out_at")
        }
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomMember {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false, foreignKey = @ForeignKey(name = "fk_room_members_tenant"))
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contract_id", nullable = false, foreignKey = @ForeignKey(name = "fk_room_members_contract"))
    private Contract contract;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false, foreignKey = @ForeignKey(name = "fk_room_members_room"))
    private Room room;

    @Column(name = "full_name", nullable = false, length = 200)
    private String fullName;

    /**
     * CCCD mã hóa AES-256. Nullable vì có thể chưa thu thập đủ thông tin.
     */
    @Column(name = "id_number_encrypted", columnDefinition = "TEXT")
    private String idNumberEncrypted;

    @Column(name = "phone", length = 20)
    private String phone;

    /**
     * TRUE = người đại diện ký hợp đồng (liên kết với Customer).
     */
    @Column(name = "is_representative", nullable = false)
    @Builder.Default
    private Boolean isRepresentative = false;

    @Column(name = "moved_in_at", nullable = false)
    private LocalDate movedInAt;

    /**
     * NULL = vẫn đang ở.
     */
    @Column(name = "moved_out_at")
    private LocalDate movedOutAt;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    // ── Business helpers ──────────────────────────────────────────────────────

    /* Check Current Resident*/
    public boolean isCurrentResident() {
        return movedOutAt == null;
    }
}
