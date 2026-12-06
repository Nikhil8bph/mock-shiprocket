package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.WalletAccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WalletAccountRepository extends JpaRepository<WalletAccountEntity, Long> {
    Optional<WalletAccountEntity> findByCompanyId(Long companyId);
}
