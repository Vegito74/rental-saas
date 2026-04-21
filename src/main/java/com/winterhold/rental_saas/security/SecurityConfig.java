package com.winterhold.rental_saas.security;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.winterhold.rental_saas.repository.SubscriptionRepository;
import com.winterhold.rental_saas.security.filter.SystemJwtFilter;
import com.winterhold.rental_saas.security.filter.SubscriptionGuardFilter;
import com.winterhold.rental_saas.security.filter.TenantJwtFilter;
import com.winterhold.rental_saas.security.handler.JwtAccessDeniedHandler;
import com.winterhold.rental_saas.security.handler.JwtAuthEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

// ============================================================
// Cấu hình 2 filter chain độc lập
// ============================================================
@Configuration
@EnableWebSecurity
@EnableMethodSecurity   // Bật @PreAuthorize, @PostAuthorize
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtUtil jwtUtil;
    private final JwtAuthEntryPoint authEntryPoint;
    private final JwtAccessDeniedHandler accessDeniedHandler;
    private final SubscriptionRepository subscriptionRepository;
    private final ObjectMapper objectMapper;

    // ----------------------------------------------------------------
    // Password Encoder — BCrypt cost 12
    // ----------------------------------------------------------------

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    // ----------------------------------------------------------------
    // Filter Chain 1 — System Admin (/system/**)
    // Order = 1 → ưu tiên match trước
    // ----------------------------------------------------------------

    @Bean
    @Order(1)
    public SecurityFilterChain systemFilterChain(
            HttpSecurity http,
            CorsConfigurationSource corsConfigurationSource
    ) throws Exception {
        http
                // Chỉ áp dụng cho /system/**
                .securityMatcher("/system/**")
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                // Tắt các config không cần cho REST API
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)

                // Stateless — không dùng session
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // Phân quyền endpoint
                .authorizeHttpRequests(auth -> auth
                        // Login không cần token
                        .requestMatchers("/system/auth/login").permitAll()
                        // Chỉ SUPER_ADMIN mới tạo/sửa system user
                        .requestMatchers("/system/users/**").hasRole("SUPER_ADMIN")
                        // Chỉ SUPER_ADMIN và FINANCE xem subscription/billing
                        .requestMatchers("/system/subscriptions/**")
                        .hasAnyRole("SUPER_ADMIN", "FINANCE")
                        .requestMatchers("/system/plans/**")
                        .hasAnyRole("SUPER_ADMIN", "FINANCE")
                        // Còn lại trong /system/** cần authenticated
                        .anyRequest().authenticated()
                )

                // Handler 401 / 403
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )

                // Thêm SystemJwtFilter trước UsernamePasswordAuthenticationFilter
                .addFilterBefore(
                        new SystemJwtFilter(jwtUtil),
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    // ----------------------------------------------------------------
    // Filter Chain 2 — Tenant User (/api/**)
    // Order = 2 → match sau system chain
    // ----------------------------------------------------------------

    @Bean
    @Order(2)
    public SecurityFilterChain tenantFilterChain(
            HttpSecurity http,
            CorsConfigurationSource corsConfigurationSource
    ) throws Exception {
        http
                .securityMatcher("/api/**")
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth
                        // Public endpoints — không cần token
                        .requestMatchers(
                                "/api/auth/login",
                                "/api/auth/refresh"
                        ).permitAll()

                        // Chỉ OWNER mới được tạo/sửa user, building, cài đặt
                        .requestMatchers("/api/users/**").hasRole("OWNER")
                        .requestMatchers("/api/buildings/*/settings").hasRole("OWNER")

                        // OWNER và STAFF đều dùng được
                        .requestMatchers("/api/**").hasAnyRole("OWNER", "STAFF")

                        .anyRequest().authenticated()
                )

                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )

                // TenantJwtFilter — parse token, set TenantContext
                .addFilterBefore(
                        new TenantJwtFilter(jwtUtil),
                        UsernamePasswordAuthenticationFilter.class
                )

                // SubscriptionGuardFilter — chạy sau TenantJwtFilter
                // Check subscription hết hạn chưa
                .addFilterAfter(
                        new SubscriptionGuardFilter(subscriptionRepository, objectMapper),
                        TenantJwtFilter.class
                );

        return http.build();
    }

    // ----------------------------------------------------------------
    // Clear TenantContext sau mỗi request
    // Dùng Filter riêng thay vì để trong TenantJwtFilter
    // vì cần đảm bảo clear dù có exception hay không
    // ----------------------------------------------------------------

    @Bean
    @Order(3)
    public SecurityFilterChain cleanupFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/api/**")
                .addFilterAfter(
                        (request, response, chain) -> {
                            try {
                                chain.doFilter(request, response);
                            } finally {
                                TenantContext.clear(); // Luôn clear dù có lỗi
                            }
                        },
                        SubscriptionGuardFilter.class
                );
        return http.build();
    }
}
