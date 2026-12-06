package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.TrackingActivityEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrackingActivityRepository extends JpaRepository<TrackingActivityEntity, Long> {
    List<TrackingActivityEntity> findByShipmentIdOrderByIdDesc(Long shipmentId);
    List<TrackingActivityEntity> findByAwbCodeOrderByIdDesc(String awbCode);
}
