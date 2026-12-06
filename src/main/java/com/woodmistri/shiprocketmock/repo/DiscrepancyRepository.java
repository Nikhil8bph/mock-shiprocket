package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.DiscrepancyEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DiscrepancyRepository extends JpaRepository<DiscrepancyEntity, Long> {
    List<DiscrepancyEntity> findByCompanyIdOrderByIdDesc(Long companyId);
    long countByCompanyId(Long companyId);
}
