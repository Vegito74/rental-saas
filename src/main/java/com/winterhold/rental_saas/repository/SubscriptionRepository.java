package com.winterhold.rental_saas.repository;

import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class SubscriptionRepository {
    public Optional<Object> findActiveByTenantId(UUID tenantId) {
        return Optional.empty();
    }
}
