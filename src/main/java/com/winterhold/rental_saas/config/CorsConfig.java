package com.winterhold.rental_saas.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

// Cho phép frontend gọi API — quan trọng với SPA (React/Vue)
// ============================================================
@Configuration
public class CorsConfig {
    // Đọc từ application.yml — khác nhau giữa dev và production
    @Value("${app.cors.allowed-origins}")
    private List<String> allowedOrigins;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // Origins được phép — chỉ định rõ, không dùng "*" khi có credentials
        config.setAllowedOrigins(allowedOrigins);

        // Methods được phép
        config.setAllowedMethods(List.of(
                "GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"
        ));

        // Headers được phép gửi lên
        config.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type",
                "X-Requested-With",
                "Accept",
                "Origin"
        ));

        // Cho phép gửi credentials (cookie, Authorization header)
        config.setAllowCredentials(true);

        // Cache preflight request trong 1 giờ — giảm số lần OPTIONS request
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // Áp dụng cho tất cả endpoint
        source.registerCorsConfiguration("/**", config);

        return source;
    }
}
