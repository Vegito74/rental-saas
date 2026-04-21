package com.winterhold.rental_saas.dto.response.auth;

import java.util.UUID;

public record LoginResponse (
        String accessToken,
        String refreshToken,
        UUID userId,
        String fullName,
        String role,
        UUID tenantId    //sẽ null nếu là system admin
) {}
