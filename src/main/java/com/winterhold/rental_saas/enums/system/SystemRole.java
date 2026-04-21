package com.winterhold.rental_saas.enums.system;

/**
 * Phân quyền quản trị hệ thống SaaS.
 * SUPER_ADMIN — toàn quyền platform
 * SUPPORT     — chỉ xem & hỗ trợ tenant, không chạm billing
 * FINANCE     — xem doanh thu, subscription, xuất báo cáo
 *
 */
public enum SystemRole {
    SUPER_ADMIN,
    SUPPORT,
    FINANCE
}
