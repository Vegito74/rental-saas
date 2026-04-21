package com.winterhold.rental_saas.exception;

import lombok.Getter;

@Getter
public class AppException extends RuntimeException{

    private final ErrorCode errorCode;
    public AppException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }
}
