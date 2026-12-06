package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.OrderItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrderItemRepository extends JpaRepository<OrderItemEntity, Long> {
    Optional<OrderItemEntity> findByIdAndOrderId(Long id, Long orderId);
}
