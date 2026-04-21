package com.winterhold.rental_saas.scheduler;

import com.winterhold.rental_saas.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

// ============================================================
// Xóa token hết hạn định kỳ — tránh bảng refresh_tokens phình to
// ============================================================
@Slf4j
@Component
@RequiredArgsConstructor
public class RefreshTokenCleanupScheduler {

    private final RefreshTokenRepository refreshTokenRepository;
    /**
     * Chạy lúc 2:00 AM mỗi ngày.
     * Xóa token đã hết hạn hơn 7 ngày — giữ lại 7 ngày
     * để có thể audit nếu cần điều tra bảo mật.
     *
     * Cron: giây phút giờ ngày tháng thứ
     */
    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void cleanupExpiredTokens() {
        // Xoá token hết hạn hơn 7 ngày trước
        Instant cutoff = Instant.now().minus(7, ChronoUnit.DAYS);

        int deleted = refreshTokenRepository.deleteExpiredTokens(cutoff);

        log.info("cleaned up {} expired refresh tokens", deleted);
    }
}
