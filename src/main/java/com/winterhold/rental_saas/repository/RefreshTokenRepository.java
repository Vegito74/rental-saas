package com.winterhold.rental_saas.repository;

import com.winterhold.rental_saas.model.RefreshToken;
import com.winterhold.rental_saas.model.User;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RefreshTokenRepository extends BaseRepository<RefreshToken>{
    Optional<RefreshToken> findByTokenHash(String tokenHash);

    // Lấy tất cả token active của user — dùng khi logout-all
    @Query("""
        SELECT rt FROM RefreshToken rt
        WHERE rt.user.id = :userId
        AND rt.revokedAt IS NULL
        AND rt.rotatedAt IS NULL
        AND rt.expiresAt > :now
        """)
    List<RefreshToken> findAllActiveByUserId(UUID userId, Instant now);

    // Tương tự cho system user
    @Query("""
        SELECT rt FROM RefreshToken rt
        WHERE rt.systemUser.id = :systemUserId
        AND rt.revokedAt IS NULL
        AND rt.rotatedAt IS NULL
        AND rt.expiresAt > :now
        """)
    List<RefreshToken> findAllActiveBySystemUserId(UUID systemUserId, Instant now);

    // Xóa token hết hạn — chạy bằng scheduler định kỳ
    @Transactional
    @Modifying
    @Query("""
        DELETE FROM RefreshToken rt
        WHERE rt.expiresAt < :cutoff
        """)
    int deleteExpiredTokens(Instant cutoff);

    UUID user(User user);
}
