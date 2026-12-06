package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.ListingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface ListingRepository extends JpaRepository<ListingEntity, Long>, JpaSpecificationExecutor<ListingEntity> {
    Optional<ListingEntity> findByCompanyIdAndId(Long companyId, Long id);
    List<ListingEntity> findByCompanyIdAndMapped(Long companyId, boolean mapped);
}
