package com.winterhold.rental_saas.repository;

import com.winterhold.rental_saas.model.Plan;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PlanRepository extends BaseRepository<Plan>{
    Optional<Plan> findByName(String name);

    // Chỉ lấy plan đang active — hiển thị cho tenant chọn
    List<Plan> findByIsActiveTrue();

    // Tìm plan phù hợp theo số phòng tối đa
    // -1 = không giới hạn
    @Query("""
        SELECT p FROM Plan p
        WHERE p.isActive = true
        AND (p.maxRooms = -1 OR p.maxRooms >= :roomCount)
        ORDER BY p.priceMonthly ASC
        """)
    List<Plan> findSuitablePlans(int roomCount);
}
