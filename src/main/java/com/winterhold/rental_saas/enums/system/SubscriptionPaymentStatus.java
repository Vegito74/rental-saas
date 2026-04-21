package com.winterhold.rental_saas.enums.system;

public enum SubscriptionPaymentStatus {
    PENDING,   // chờ thanh toán / chờ xác nhận
    SUCCESS,   // đã thanh toán thành công
    FAILED,    // thanh toán thất bại
    REFUNDED   // đã hoàn tiền
}
