package com.winterhold.rental_saas.repository;

import com.winterhold.rental_saas.enums.system.SystemUserStatus;
import com.winterhold.rental_saas.model.SystemUser;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SystemUserRepository extends BaseRepository<SystemUser>{
    Optional<SystemUser> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByStatus(SystemUserStatus status);
}
