package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.ShipmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface ShipmentRepository extends JpaRepository<ShipmentEntity, Long>, JpaSpecificationExecutor<ShipmentEntity> {
    Optional<ShipmentEntity> findByCompanyIdAndId(Long companyId, Long id);
    Optional<ShipmentEntity> findByCompanyIdAndAwbCode(Long companyId, String awbCode);
    Optional<ShipmentEntity> findByAwbCode(String awbCode);
    List<ShipmentEntity> findByCompanyIdAndOrderId(Long companyId, Long orderId);
    List<ShipmentEntity> findByCompanyIdAndIdIn(Long companyId, List<Long> ids);
    List<ShipmentEntity> findByCompanyIdAndAwbCodeIn(Long companyId, List<String> awbs);
}
