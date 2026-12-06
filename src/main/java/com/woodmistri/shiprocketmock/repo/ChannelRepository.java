package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.ChannelEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChannelRepository extends JpaRepository<ChannelEntity, Long> {
    List<ChannelEntity> findByCompanyIdOrderByIdAsc(Long companyId);
    Optional<ChannelEntity> findByCompanyIdAndId(Long companyId, Long id);
    boolean existsByCompanyIdAndNameIgnoreCase(Long companyId, String name);
    long countByCompanyId(Long companyId);
}
