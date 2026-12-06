package com.woodmistri.shiprocketmock.facade;

import com.woodmistri.shiprocketmock.dtos.common.NdrCaseDto;
import com.woodmistri.shiprocketmock.dtos.common.NdrHistoryDto;
import com.woodmistri.shiprocketmock.entities.NdrCaseEntity;
import com.woodmistri.shiprocketmock.entities.NdrHistoryEntity;
import com.woodmistri.shiprocketmock.mapper.PersistenceMapper;
import com.woodmistri.shiprocketmock.repo.NdrCaseRepository;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class NdrFacade {

    private final NdrCaseRepository ndrCaseRepository;
    private final PersistenceMapper persistenceMapper;

    @Transactional(readOnly = true)
    public Page<NdrCaseDto> findAll(Pageable pageable) {
        return ndrCaseRepository.findAllByOrderByIdDesc(pageable).map(persistenceMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Page<NdrCaseDto> findByDateRange(LocalDateTime from, LocalDateTime to, Pageable pageable) {
        return ndrCaseRepository.findByDateRange(from, to, pageable).map(persistenceMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<NdrCaseDto> findByAwbCode(String awbCode) {
        return persistenceMapper.toNdrCaseDtos(ndrCaseRepository.findByAwbCodeOrderByIdDesc(awbCode));
    }

    @Transactional(readOnly = true)
    public long countAll() {
        return ndrCaseRepository.count();
    }

    @Transactional
    public NdrCaseDto createWithHistory(NdrCaseDto caseDto, NdrHistoryDto initialHistory) {
        LocalDateTime now = SandboxUtils.nowIst();
        NdrCaseEntity entity = persistenceMapper.toEntity(caseDto);
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(now);
        }
        entity.setUpdatedAt(now);

        NdrHistoryEntity historyEntity = persistenceMapper.toEntity(initialHistory);
        historyEntity.setNdrCase(entity);
        if (historyEntity.getCreatedAt() == null) {
            historyEntity.setCreatedAt(now);
        }
        entity.getHistory().add(historyEntity);

        return persistenceMapper.toDto(ndrCaseRepository.save(entity));
    }

    @Transactional
    public NdrCaseDto addHistoryAndSave(NdrCaseDto caseDto, NdrHistoryDto historyDto) {
        LocalDateTime now = SandboxUtils.nowIst();
        NdrCaseEntity existing = ndrCaseRepository.findById(caseDto.getId())
                .orElseThrow(() -> new IllegalStateException("NDR case not found: " + caseDto.getId()));
        existing.setStatus(caseDto.getStatus());
        existing.setStatusCode(caseDto.getStatusCode());
        existing.setEscalationStatus(caseDto.getEscalationStatus());
        existing.setAttempts(caseDto.getAttempts());
        existing.setReason(caseDto.getReason());
        existing.setCustomerPhone(caseDto.getCustomerPhone());
        existing.setCustomerAddress(caseDto.getCustomerAddress());
        existing.setCustomerAddress2(caseDto.getCustomerAddress2());
        existing.setUpdatedAt(now);

        NdrHistoryEntity historyEntity = persistenceMapper.toEntity(historyDto);
        historyEntity.setNdrCase(existing);
        if (historyEntity.getCreatedAt() == null) {
            historyEntity.setCreatedAt(now);
        }
        existing.getHistory().add(historyEntity);

        return persistenceMapper.toDto(ndrCaseRepository.save(existing));
    }
}
