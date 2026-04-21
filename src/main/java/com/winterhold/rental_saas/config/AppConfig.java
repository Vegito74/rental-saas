package com.winterhold.rental_saas.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableAsync        // Bật @Async cho AuditLogService
@EnableScheduling   // Bật @Scheduled cho RefreshTokenCleanupScheduler
public class AppConfig {
}
