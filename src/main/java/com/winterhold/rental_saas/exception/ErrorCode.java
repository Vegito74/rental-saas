package com.winterhold.rental_saas.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    // Auth
    INVALID_CREDENTIALS     (HttpStatus.UNAUTHORIZED,  "Email hoặc mật khẩu không đúng"),
    ACCOUNT_LOCKED          (HttpStatus.UNAUTHORIZED,  "Tài khoản bị khóa tạm thời do đăng nhập sai quá nhiều lần"),
    ACCOUNT_INACTIVE        (HttpStatus.FORBIDDEN,     "Tài khoản chưa được kích hoạt hoặc đã bị vô hiệu hóa"),
    INVALID_REFRESH_TOKEN   (HttpStatus.UNAUTHORIZED,  "Refresh token không hợp lệ hoặc đã hết hạn"),
    TOKEN_REUSE_DETECTED    (HttpStatus.UNAUTHORIZED,  "Phát hiện token bị tái sử dụng. Toàn bộ phiên đăng nhập đã bị thu hồi"),
    SUBSCRIPTION_EXPIRED    (HttpStatus.FORBIDDEN,     "Gói dịch vụ đã hết hạn"),

    // Common
    NOT_FOUND               (HttpStatus.NOT_FOUND,     "Không tìm thấy dữ liệu"),
    FORBIDDEN               (HttpStatus.FORBIDDEN,     "Không có quyền thực hiện hành động này"),
    UNAUTHORIZED            (HttpStatus.UNAUTHORIZED,  "Chưa xác thực");

    private final HttpStatus httpStatus;
    private final String message;
}
