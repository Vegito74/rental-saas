package com.winterhold.rental_saas.repository;

import com.winterhold.rental_saas.enums.TenantStatus;
import com.winterhold.rental_saas.model.Tenant;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TenantRepository extends BaseRepository<Tenant>{
    Optional<Tenant> findByEmail(String email);
    boolean existsByEmail(String email);
    // Tìm tenant còn active — dùng trong system dashboard
    long countByStatus(TenantStatus status);
}

