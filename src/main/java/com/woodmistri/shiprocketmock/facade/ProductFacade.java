package com.woodmistri.shiprocketmock.facade;

import com.woodmistri.shiprocketmock.dtos.common.ProductDto;
import com.woodmistri.shiprocketmock.entities.ProductEntity;
import com.woodmistri.shiprocketmock.mapper.PersistenceMapper;
import com.woodmistri.shiprocketmock.repo.ProductRepository;
import com.woodmistri.shiprocketmock.repo.ProductSpecifications;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProductFacade {

    private final ProductRepository productRepository;
    private final PersistenceMapper persistenceMapper;

    @Transactional(readOnly = true)
    public Page<ProductDto> searchProducts(Long companyId, String filterBy, String filter, Pageable pageable) {
        return productRepository.findAll(ProductSpecifications.filterProducts(companyId, filterBy, filter), pageable)
                .map(persistenceMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<ProductDto> findByCompanyIdAndId(Long companyId, Long id) {
        return productRepository.findByCompanyIdAndId(companyId, id).map(persistenceMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<ProductDto> findByCompanyIdAndSku(Long companyId, String sku) {
        return productRepository.findByCompanyIdAndSkuIgnoreCase(companyId, sku).map(persistenceMapper::toDto);
    }

    @Transactional(readOnly = true)
    public boolean existsBySku(String sku) {
        return productRepository.existsBySkuIgnoreCase(sku);
    }

    @Transactional(readOnly = true)
    public long countAll() {
        return productRepository.count();
    }

    @Transactional
    public ProductDto save(ProductDto dto) {
        ProductEntity entity = persistenceMapper.toEntity(dto);
        LocalDateTime now = SandboxUtils.nowIst();
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(now);
        }
        entity.setUpdatedAt(now);
        return persistenceMapper.toDto(productRepository.save(entity));
    }
}
