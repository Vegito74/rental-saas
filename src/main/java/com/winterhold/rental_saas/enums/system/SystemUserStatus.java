package com.winterhold.rental_saas.enums.system;

/**
 * Trạng thái tài khoản system admin.
 *   ACTIVE   — đang hoạt động bình thường
 *   INACTIVE — tạm vô hiệu hóa (nghỉ phép, off-board tạm thời)
 *   LOCKED   — bị khóa do đăng nhập sai quá nhiều lần
 */
public enum SystemUserStatus {
    ACTIVE,
    INACTIVE,
    LOCKED
}
