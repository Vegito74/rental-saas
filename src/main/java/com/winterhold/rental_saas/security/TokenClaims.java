package com.winterhold.rental_saas.security;

import com.winterhold.rental_saas.enums.system.TokenType;

import java.util.UUID;

/**
 * Immutable record chứa claims sau khi parse JWT thành công.
 * Dùng record thay vì class vì đây là data holder thuần túy.
 */
public record TokenClaims(
        UUID userId,
        UUID tenantId,    // NULL nếu là SYSTEM token
        String role,
        TokenType tokenType
) {
    public boolean isTenantToken() {
        return tokenType == TokenType.TENANT;
    }

    public boolean isSystemToken() {
        return tokenType == TokenType.SYSTEM;
    }
}
