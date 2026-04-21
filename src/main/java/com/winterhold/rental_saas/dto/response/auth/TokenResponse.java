package com.winterhold.rental_saas.dto.response.auth;

public record TokenResponse (
        String accessToken,
        String refreshToken
){}
