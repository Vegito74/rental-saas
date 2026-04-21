package com.winterhold.rental_saas.model;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@MappedSuperclass
@Getter
@Setter
public class SoftDeleteEntity extends BaseEntity {
    @Column(name = "delete_at")
    private Instant deletedAt;
}
