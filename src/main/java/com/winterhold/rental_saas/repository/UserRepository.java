package com.winterhold.rental_saas.repository;

import com.winterhold.rental_saas.enums.TenantStatus;
import com.winterhold.rental_saas.model.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends BaseRepository<User> {

    // Tìm theo email - dùng khi login
    Optional<User> findByEmail(String email);

    // Email  toàn bộ hệ thống
    boolean existsByEmail(String email);

    // Lấy toàn bộ user của 1 tenant
    List<User> findByTenantId(UUID tenantId);

    // Đếm staff của tenant - check giới hạn plan
    @Query("""
            SELECT COUNT(U) FROM User u 
            WHERE u.tenant.id = :tenantId
            AND u.status = :status
            """)
    long countByTenantIdAndStatus(@Param("status") TenantStatus status);

    // Tìm user theo tenant + role - phân quyền
    @Query("""
        SELECT u FROM User u
        WHERE u.tenant.id = :tenantId
        AND u.role = :role
        AND u.status = 'ACTIVE'
        """)
        List<User> findActiveByTenantIdAndRole(@Param("tenantId") UUID tenantId, @Param("role") String role);

}

