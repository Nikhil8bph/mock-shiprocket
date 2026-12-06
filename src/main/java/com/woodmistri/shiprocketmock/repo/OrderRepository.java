package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<OrderEntity, Long>, JpaSpecificationExecutor<OrderEntity> {
    Optional<OrderEntity> findByCompanyIdAndId(Long companyId, Long id);
    Optional<OrderEntity> findByCompanyIdAndChannelOrderId(Long companyId, String channelOrderId);
    boolean existsByCompanyIdAndChannelOrderId(Long companyId, String channelOrderId);
    List<OrderEntity> findByCompanyIdAndIdIn(Long companyId, List<Long> ids);
    List<OrderEntity> findByCompanyIdAndIsInternational(Long companyId, int isInternational);
}
