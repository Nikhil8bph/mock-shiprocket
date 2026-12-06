package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.BankDetailEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BankDetailRepository extends JpaRepository<BankDetailEntity, Long> {
    long countByCompanyId(Long companyId);
}
