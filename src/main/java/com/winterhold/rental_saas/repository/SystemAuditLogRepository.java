package com.winterhold.rental_saas.repository;

import com.winterhold.rental_saas.model.SystemAuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface SystemAuditLogRepository extends BaseRepository<SystemAuditLog> {

    // Log theo system user
    @Query("""
        SELECT a FROM SystemAuditLog a
        WHERE a.systemUser.id = :systemUserId
        ORDER BY a.createdAt DESC
        """)
    Page<SystemAuditLog> findBySystemUserId(UUID systemUserId, Pageable pageable);

    // Log theo target tenant — xem admin đã làm gì với tenant này
    @Query("""
        SELECT a FROM SystemAuditLog a
        WHERE a.targetTenant.id = :tenantId
        ORDER BY a.createdAt DESC
        """)
    Page<SystemAuditLog> findByTargetTenantId(UUID tenantId, Pageable pageable);

    // Log các action nhạy cảm — IMPERSONATE, SUSPEND, DELETE
    @Query("""
        SELECT a FROM SystemAuditLog a
        WHERE a.action IN ('IMPERSONATE', 'TENANT_SUSPEND', 'TENANT_DELETE')
        ORDER BY a.createdAt DESC
        """)
    Page<SystemAuditLog> findSensitiveActions(Pageable pageable);
}

