package com.winterhold.rental_saas.service;

import com.winterhold.rental_saas.enums.AuditLogsAction;
import com.winterhold.rental_saas.model.AuditLog;
import com.winterhold.rental_saas.repository.AuditLogRepository;
import com.winterhold.rental_saas.repository.TenantRepository;
import com.winterhold.rental_saas.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogService {
    private final AuditLogRepository auditLogRepository;
    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;

    // ----------------------------------------------------------------
    // Log đơn giản — không có snapshot data
    // Dùng cho: LOGIN, LOGOUT, EXPORT
    // ----------------------------------------------------------------

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(UUID tenantId,
                    UUID userId,
                    String action,
                    String entityType,
                    UUID entityId,
                    String ipAddress) {
        log(tenantId, userId, action, entityType, entityId,
                null, null, ipAddress, null);
    }

    // ----------------------------------------------------------------
    // Log đầy đủ — có snapshot trước và sau khi thay đổi
    // Dùng cho: CREATE, UPDATE, DELETE
    // ----------------------------------------------------------------

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(UUID tenantId,
                    UUID userId,
                    String action,
                    String entityType,
                    UUID entityId,
                    Map<String, Object> oldValues,
                    Map<String, Object> newValues,
                    String ipAddress,
                    String userAgent) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .tenant(tenantId != null
                            ? tenantRepository.getReferenceById(tenantId)
                            : null)
                    .user(userId != null
                            ? userRepository.getReferenceById(userId)
                            : null)
                    .action(AuditLogsAction.valueOf(action))
                    .entityType(entityType)
                    .entityId(entityId)
                    .oldValues(oldValues)
                    .newValues(newValues)
                    .ipAddress(ipAddress)
                    .userAgent(userAgent)
                    .build();

            auditLogRepository.save(auditLog);

        } catch (Exception e) {
            // Không bao giờ để lỗi audit làm fail request chính
            // Chỉ log warning, không throw exception
            log.warn("Failed to save audit log: action={}, entity={}, id={}, error={}",
                    action, entityType, entityId, e.getMessage());
        }
    }

    // ----------------------------------------------------------------
    // Typed method — rõ ràng hơn khi gọi ở service khác
    // ----------------------------------------------------------------

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logCreate(UUID tenantId,
                          UUID userId,
                          String entityType,
                          UUID entityId,
                          Map<String, Object> newValues,
                          String ipAddress) {
        log(tenantId, userId, "CREATE", entityType, entityId,
                null, newValues, ipAddress, null);
    }

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logUpdate(UUID tenantId,
                          UUID userId,
                          String entityType,
                          UUID entityId,
                          Map<String, Object> oldValues,
                          Map<String, Object> newValues,
                          String ipAddress) {
        log(tenantId, userId, "UPDATE", entityType, entityId,
                oldValues, newValues, ipAddress, null);
    }

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logDelete(UUID tenantId,
                          UUID userId,
                          String entityType,
                          UUID entityId,
                          Map<String, Object> oldValues,
                          String ipAddress) {
        log(tenantId, userId, "DELETE", entityType, entityId,
                oldValues, null, ipAddress, null);
    }


}
