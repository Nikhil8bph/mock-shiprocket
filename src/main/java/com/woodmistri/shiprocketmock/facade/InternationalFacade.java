package com.woodmistri.shiprocketmock.facade;

import com.woodmistri.shiprocketmock.dtos.common.BankDetailDto;
import com.woodmistri.shiprocketmock.dtos.common.InternationalKycDto;
import com.woodmistri.shiprocketmock.entities.BankDetailEntity;
import com.woodmistri.shiprocketmock.entities.InternationalKycEntity;
import com.woodmistri.shiprocketmock.mapper.PersistenceMapper;
import com.woodmistri.shiprocketmock.repo.BankDetailRepository;
import com.woodmistri.shiprocketmock.repo.InternationalKycRepository;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class InternationalFacade {

    private final InternationalKycRepository internationalKycRepository;
    private final BankDetailRepository bankDetailRepository;
    private final PersistenceMapper persistenceMapper;

    @Transactional
    public InternationalKycDto saveKyc(InternationalKycDto dto) {
        InternationalKycEntity entity = persistenceMapper.toEntity(dto);
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(SandboxUtils.nowIst());
        }
        return persistenceMapper.toDto(internationalKycRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public long countKycByCompanyId(Long companyId) {
        return internationalKycRepository.countByCompanyId(companyId);
    }

    @Transactional
    public BankDetailDto saveBankDetails(BankDetailDto dto) {
        BankDetailEntity entity = persistenceMapper.toEntity(dto);
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(SandboxUtils.nowIst());
        }
        return persistenceMapper.toDto(bankDetailRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public long countBankDetailsByCompanyId(Long companyId) {
        return bankDetailRepository.countByCompanyId(companyId);
    }
}
