package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.InternationalKycEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InternationalKycRepository extends JpaRepository<InternationalKycEntity, Long> {
    long countByCompanyId(Long companyId);
}
