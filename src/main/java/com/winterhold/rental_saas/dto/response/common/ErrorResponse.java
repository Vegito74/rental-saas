package com.winterhold.rental_saas.dto.response.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

public record ErrorResponse(
        int status,
        String error,
        String message,
        Instant timestamp
) {}
