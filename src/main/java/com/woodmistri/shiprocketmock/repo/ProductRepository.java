package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<ProductEntity, Long>, JpaSpecificationExecutor<ProductEntity> {
    Optional<ProductEntity> findByCompanyIdAndId(Long companyId, Long id);
    Optional<ProductEntity> findByCompanyIdAndSkuIgnoreCase(Long companyId, String sku);
    boolean existsBySkuIgnoreCase(String sku);
}
