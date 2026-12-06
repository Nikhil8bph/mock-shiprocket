package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.PickupLocationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PickupLocationRepository extends JpaRepository<PickupLocationEntity, Long> {
    List<PickupLocationEntity> findByCompanyIdOrderByIsPrimaryLocationDescIdAsc(Long companyId);
    Optional<PickupLocationEntity> findByCompanyIdAndPickupLocationIgnoreCase(Long companyId, String pickupLocation);
    Optional<PickupLocationEntity> findByCompanyIdAndPickupCodeIgnoreCase(Long companyId, String pickupCode);
    Optional<PickupLocationEntity> findByCompanyIdAndId(Long companyId, Long id);
}
