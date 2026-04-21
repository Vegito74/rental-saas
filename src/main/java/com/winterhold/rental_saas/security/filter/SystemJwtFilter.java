package com.winterhold.rental_saas.security.filter;

import com.winterhold.rental_saas.enums.system.TokenType;
import com.winterhold.rental_saas.security.JwtUtil;
import com.winterhold.rental_saas.security.TokenClaims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

// ============================================================
// Filter cho /system/** — xử lý token của system admin
// ============================================================
@Slf4j
@RequiredArgsConstructor
public class SystemJwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String token = jwtUtil.extractFromHeader(
                    request.getHeader("Authorization")
            );

            if (token != null && jwtUtil.validateToken(token)) {
                TokenClaims claims = jwtUtil.parseToken(token);

                // Chỉ chấp nhận SYSTEM token ở filter này
                // Ngăn tenant user gọi vào /system/**
                if (claims.tokenType() == TokenType.SYSTEM) {

                    // System admin không cần TenantContext
                    var authentication = new UsernamePasswordAuthenticationToken(
                            claims.userId(),
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + claims.role()))
                    );
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        } catch (Exception e) {
            log.warn("Cannot set system authentication: {}", e.getMessage());
        } finally {
            filterChain.doFilter(request, response);
        }
    }
}
