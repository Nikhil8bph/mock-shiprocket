package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.BlockedPincodeEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BlockedPincodeRepository extends JpaRepository<BlockedPincodeEntity, Long> {
    Optional<BlockedPincodeEntity> findByCompanyIdAndPincode(Long companyId, String pincode);
    boolean existsByCompanyIdAndPincodeAndBlockedTrue(Long companyId, String pincode);
    Page<BlockedPincodeEntity> findByCompanyIdAndBlockedTrueOrderByPincodeAsc(Long companyId, Pageable pageable);
    List<BlockedPincodeEntity> findByCompanyIdAndBlockedTrueAndPincodeStartingWithOrderByPincodeAsc(Long companyId, String prefix);
    List<BlockedPincodeEntity> findByCompanyIdAndBlockedTrueOrderByPincodeAsc(Long companyId);
}
