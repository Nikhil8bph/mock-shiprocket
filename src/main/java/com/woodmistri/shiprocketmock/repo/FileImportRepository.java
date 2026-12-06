package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.FileImportEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FileImportRepository extends JpaRepository<FileImportEntity, Long> {
    Optional<FileImportEntity> findByCompanyIdAndId(Long companyId, Long id);
}
