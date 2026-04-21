package com.winterhold.rental_saas.dto.request.auth;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest (
    @NotBlank
    String refreshToken
){}
