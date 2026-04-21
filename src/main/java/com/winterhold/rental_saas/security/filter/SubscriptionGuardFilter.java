package com.winterhold.rental_saas.security.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.winterhold.rental_saas.model.Subscription;
import com.winterhold.rental_saas.repository.SubscriptionRepository;
import com.winterhold.rental_saas.security.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;


// ============================================================
// Check subscription còn hạn không — chạy sau TenantJwtFilter
// Tenant hết hạn → chỉ cho GET, chặn POST/PUT/DELETE
// ============================================================
@RequiredArgsConstructor
public class SubscriptionGuardFilter extends OncePerRequestFilter {

    private final SubscriptionRepository subscriptionRepository;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        UUID tenantId = TenantContext.getTenantId();

        // Chỉ check khi đã authenticated (có tenantId trong context)
        if (tenantId != null
                && SecurityContextHolder.getContext().getAuthentication() != null) {

            Subscription subscription = (Subscription) subscriptionRepository
                    .findActiveByTenantId(tenantId)
                    .orElse(null);

            boolean isExpired = subscription == null
                    || subscription.getExpiresAt().isBefore(Instant.now());

            // Hết hạn + không phải GET → chặn, trả 403 với message rõ ràng
            if (isExpired && !request.getMethod().equalsIgnoreCase("GET")) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                objectMapper.writeValue(response.getOutputStream(), Map.of(
                        "status", 403,
                        "error", "SUBSCRIPTION_EXPIRED",
                        "message", "Gói dịch vụ đã hết hạn. Vui lòng gia hạn để tiếp tục sử dụng.",
                        "timestamp", Instant.now().toString()
                ));
                return; // Dừng filter chain
            }
        }

        filterChain.doFilter(request, response);
    }
}
