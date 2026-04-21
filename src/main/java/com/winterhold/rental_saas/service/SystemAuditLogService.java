package com.winterhold.rental_saas.service;

import com.winterhold.rental_saas.enums.system.SystemAuditAction;
import com.winterhold.rental_saas.model.SystemAuditLog;
import com.winterhold.rental_saas.repository.SystemAuditLogRepository;
import com.winterhold.rental_saas.repository.SystemUserRepository;
import com.winterhold.rental_saas.repository.TenantRepository;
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
public class SystemAuditLogService {

    private final SystemAuditLogRepository systemAuditLogRepository;
    private final SystemUserRepository systemUserRepository;
    private final TenantRepository tenantRepository;

    // ----------------------------------------------------------------
    // Log đơn giản — LOGIN / LOGOUT
    // ----------------------------------------------------------------

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(UUID systemUserId,
                    String action,
                    String entityType,
                    UUID entityId,
                    String ipAddress) {
        log(systemUserId, null, action, entityType,
                entityId, null, null, ipAddress, null, null);
    }

    // ----------------------------------------------------------------
    // Log đầy đủ — có target tenant + snapshot + reason
    // ----------------------------------------------------------------

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(UUID systemUserId,
                    UUID targetTenantId,
                    String action,
                    String entityType,
                    UUID entityId,
                    Map<String, Object> oldValues,
                    Map<String, Object> newValues,
                    String ipAddress,
                    String userAgent,
                    String reason) {
        try {
            SystemAuditLog auditLog = SystemAuditLog.builder()
                    .systemUser(systemUserId != null
                            ? systemUserRepository.getReferenceById(systemUserId)
                            : null)
                    .targetTenant(targetTenantId != null
                            ? tenantRepository.getReferenceById(targetTenantId)
                            : null)
                    .action(SystemAuditAction.valueOf(action))
                    .entityType(entityType)
                    .entityId(entityId)
                    .oldValues(oldValues)
                    .newValues(newValues)
                    .ipAddress(ipAddress)
                    .userAgent(userAgent)
                    .reason(reason)
                    .build();

            systemAuditLogRepository.save(auditLog);

        } catch (Exception e) {
            log.warn("Failed to save system audit log: action={}, entity={}, id={}, error={}",
                    action, entityType, entityId, e.getMessage());
        }
    }

    // ----------------------------------------------------------------
    // Typed methods — cho các action nhạy cảm bắt buộc có reason
    // ----------------------------------------------------------------

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logTenantSuspend(UUID systemUserId,
                                 UUID targetTenantId,
                                 Map<String, Object> oldValues,
                                 String reason,
                                 String ipAddress) {
        log(systemUserId, targetTenantId, "TENANT_SUSPEND",
                "Tenant", targetTenantId,
                oldValues, null, ipAddress, null, reason);
    }

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logImpersonate(UUID systemUserId,
                               UUID targetTenantId,
                               String reason,
                               String ipAddress) {
        log(systemUserId, targetTenantId, "IMPERSONATE",
                "Tenant", targetTenantId,
                null, null, ipAddress, null, reason);
    }

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logSubscriptionChange(UUID systemUserId,
                                      UUID targetTenantId,
                                      UUID subscriptionId,
                                      Map<String, Object> oldValues,
                                      Map<String, Object> newValues,
                                      String ipAddress) {
        log(systemUserId, targetTenantId, "SUBSCRIPTION_CHANGE",
                "Subscription", subscriptionId,
                oldValues, newValues, ipAddress, null, null);
    }
}
