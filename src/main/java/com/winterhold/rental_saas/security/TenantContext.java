package com.winterhold.rental_saas.security;

import java.util.UUID;

// ============================================================
// Lưu tenantId vào ThreadLocal — mỗi request có 1 thread riêng
// Phải clear sau mỗi request tránh leak dữ liệu giữa các request
// ============================================================
public class TenantContext {

    // ThreadLocal đảm bảo mỗi thread (request) có giá trị độc lập
    // InheritableThreadLocal nếu cần truyền sang child thread (async)
    private static final ThreadLocal<UUID> TENANT_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> ROLE = new ThreadLocal<>();

    public static void setTenantId(UUID tenantId) {
        TENANT_ID.set(tenantId);
    }

    public static UUID getTenantId() {
        return TENANT_ID.get();
    }

    public static void setRole(String role) {
        ROLE.set(role);
    }

    public static String getRole() {
        return ROLE.get();
    }

    /**
     * QUAN TRỌNG — phải gọi clear() sau mỗi request.
     * Nếu không clear, thread được tái sử dụng (thread pool)
     * sẽ mang tenantId của request trước sang request sau
     * → cực kỳ nguy hiểm với multi-tenant.
     */
    public static void clear() {
        TENANT_ID.remove();
        ROLE.remove();
    }
}
