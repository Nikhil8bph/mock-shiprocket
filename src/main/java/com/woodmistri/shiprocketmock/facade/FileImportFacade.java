package com.woodmistri.shiprocketmock.facade;

import com.woodmistri.shiprocketmock.dtos.common.FileImportDto;
import com.woodmistri.shiprocketmock.entities.FileImportEntity;
import com.woodmistri.shiprocketmock.mapper.PersistenceMapper;
import com.woodmistri.shiprocketmock.repo.FileImportRepository;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FileImportFacade {

    private final FileImportRepository fileImportRepository;
    private final PersistenceMapper persistenceMapper;

    @Transactional
    public FileImportDto save(FileImportDto dto) {
        FileImportEntity entity = persistenceMapper.toEntity(dto);
        LocalDateTime now = SandboxUtils.nowIst();
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(now);
        }
        entity.setUpdatedAt(now);
        return persistenceMapper.toDto(fileImportRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public Optional<FileImportDto> findByCompanyIdAndId(Long companyId, Long id) {
        return fileImportRepository.findByCompanyIdAndId(companyId, id)
                .map(persistenceMapper::toDto);
    }
}
