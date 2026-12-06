package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.CourierEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourierRepository extends JpaRepository<CourierEntity, Long> {
    List<CourierEntity> findByStatusOrderByIdAsc(int status);
    List<CourierEntity> findAllByOrderByIdAsc();
}
