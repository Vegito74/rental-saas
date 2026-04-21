package com.winterhold.rental_saas.repository;

import com.winterhold.rental_saas.model.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.UUID;

@Repository
public interface AuditLogRepository extends BaseRepository<AuditLog>{
    // Lấy log theo tenant — phân trang
    @Query("""
        SELECT a FROM AuditLog a
        WHERE a.tenant.id = :tenantId
        ORDER BY a.createdAt DESC
        """)
    Page<AuditLog> findByTenantId(UUID tenantId, Pageable pageable);

    // Lấy log theo entity cụ thể — xem lịch sử thay đổi
    @Query("""
        SELECT a FROM AuditLog a
        WHERE a.entityType = :entityType
        AND a.entityId = :entityId
        ORDER BY a.createdAt DESC
        """)
    Page<AuditLog> findByEntity(String entityType, UUID entityId, Pageable pageable);

    // Lấy log theo user trong khoảng thời gian
    @Query("""
        SELECT a FROM AuditLog a
        WHERE a.user.id = :userId
        AND a.createdAt BETWEEN :from AND :to
        ORDER BY a.createdAt DESC
        """)
    Page<AuditLog> findByUserIdAndDateRange(
            UUID userId, Instant from, Instant to, Pageable pageable
    );
}
