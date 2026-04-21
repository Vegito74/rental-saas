package com.winterhold.rental_saas.security.filter;

import com.winterhold.rental_saas.enums.system.TokenType;
import com.winterhold.rental_saas.security.JwtUtil;
import com.winterhold.rental_saas.security.TenantContext;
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
// Filter cho /api/** — xử lý token của tenant user
// OncePerRequestFilter đảm bảo chỉ chạy 1 lần mỗi request
// ============================================================
@Slf4j
@RequiredArgsConstructor
public class TenantJwtFilter extends OncePerRequestFilter {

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

                // Chỉ chấp nhận TENANT token ở filter này
                // Ngăn system admin dùng token của mình gọi /api/**
                if (claims.tokenType() == TokenType.TENANT) {

                    // Set TenantContext — dùng xuyên suốt request
                    TenantContext.setTenantId(claims.tenantId());
                    TenantContext.setRole(claims.role());

                    // Set SecurityContext — Spring Security dùng để check @PreAuthorize
                    var authentication = new UsernamePasswordAuthenticationToken(
                            claims.userId(),
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + claims.role()))
                    );
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        } catch (Exception e) {
            // Không throw exception — để request đi tiếp
            // Spring Security sẽ tự reject nếu không có authentication
            log.warn("Cannot set tenant authentication: {}", e.getMessage());
        } finally {
            filterChain.doFilter(request, response);
        }
    }
}
