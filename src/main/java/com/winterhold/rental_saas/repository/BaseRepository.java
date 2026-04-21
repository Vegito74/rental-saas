package com.winterhold.rental_saas.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.UUID;

// @NoRepositoryBean — Spring không tạo bean cho interface này
// chỉ dùng để extend ở các repository cụ thể
@NoRepositoryBean
public interface BaseRepository<T> extends JpaRepository<T, UUID> {

}
