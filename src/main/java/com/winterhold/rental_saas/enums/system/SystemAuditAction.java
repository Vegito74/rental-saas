package com.winterhold.rental_saas.enums.system;

/**
 * Các hành động của System Admin được ghi vào system_audit_logs.
 *
 * Nhóm Tenant Management:
 *   TENANT_CREATE, TENANT_UPDATE, TENANT_SUSPEND, TENANT_ACTIVATE, TENANT_DELETE
 *
 * Nhóm Subscription & Plan:
 *   PLAN_CREATE, PLAN_UPDATE, PLAN_DEACTIVATE
 *   SUBSCRIPTION_CHANGE, SUBSCRIPTION_EXTEND, SUBSCRIPTION_CANCEL
 *
 * Nhóm System User:
 *   SYSTEM_USER_CREATE, SYSTEM_USER_UPDATE, SYSTEM_USER_DEACTIVATE
 *   SYSTEM_USER_RESET_PASSWORD
 *
 * Nhóm Truy cập đặc biệt:
 *   IMPERSONATE       — admin đăng nhập giả dạng tenant để hỗ trợ (cần reason)
 *   DATA_EXPORT       — xuất dữ liệu tenant
 *   CONFIG_UPDATE     — thay đổi cấu hình hệ thống
 *
 * Nhóm Auth:
 *   LOGIN, LOGOUT
 */
public enum SystemAuditAction {

    // Tenant
    TENANT_CREATE,
    TENANT_UPDATE,
    TENANT_SUSPEND,
    TENANT_ACTIVATE,
    TENANT_DELETE,

    // Plan
    PLAN_CREATE,
    PLAN_UPDATE,
    PLAN_DEACTIVATE,

    // Subscription
    SUBSCRIPTION_CHANGE,
    SUBSCRIPTION_EXTEND,
    SUBSCRIPTION_CANCEL,

    // System User
    SYSTEM_USER_CREATE,
    SYSTEM_USER_UPDATE,
    SYSTEM_USER_DEACTIVATE,
    SYSTEM_USER_RESET_PASSWORD,

    // Truy cập đặc biệt
    IMPERSONATE,
    DATA_EXPORT,
    CONFIG_UPDATE,

    // Auth
    LOGIN,
    LOGOUT
}
