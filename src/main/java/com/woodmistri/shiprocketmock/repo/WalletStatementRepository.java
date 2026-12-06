package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.WalletStatementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WalletStatementRepository extends JpaRepository<WalletStatementEntity, Long>, JpaSpecificationExecutor<WalletStatementEntity> {
    long countByCompanyId(Long companyId);
}
