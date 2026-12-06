package com.woodmistri.shiprocketmock.facade;

import com.woodmistri.shiprocketmock.dtos.common.DiscrepancyDto;
import com.woodmistri.shiprocketmock.dtos.common.WalletAccountDto;
import com.woodmistri.shiprocketmock.dtos.common.WalletStatementDto;
import com.woodmistri.shiprocketmock.entities.DiscrepancyEntity;
import com.woodmistri.shiprocketmock.entities.WalletAccountEntity;
import com.woodmistri.shiprocketmock.entities.WalletStatementEntity;
import com.woodmistri.shiprocketmock.mapper.PersistenceMapper;
import com.woodmistri.shiprocketmock.repo.DiscrepancyRepository;
import com.woodmistri.shiprocketmock.repo.WalletAccountRepository;
import com.woodmistri.shiprocketmock.repo.WalletStatementRepository;
import com.woodmistri.shiprocketmock.repo.WalletStatementSpecifications;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AccountFacade {

    private final WalletAccountRepository walletAccountRepository;
    private final WalletStatementRepository walletStatementRepository;
    private final DiscrepancyRepository discrepancyRepository;
    private final PersistenceMapper persistenceMapper;

    @Transactional
    public WalletAccountDto getOrCreateWallet(Long companyId) {
        WalletAccountEntity entity = walletAccountRepository.findByCompanyId(companyId)
                .orElseGet(() -> {
                    WalletAccountEntity created = new WalletAccountEntity();
                    created.setCompanyId(companyId);
                    created.setBalanceAmount(new BigDecimal("10000.00"));
                    created.setUpdatedAt(SandboxUtils.nowIst());
                    return walletAccountRepository.save(created);
                });
        return persistenceMapper.toDto(entity);
    }

    @Transactional
    public WalletAccountDto debitWalletAndRecordStatement(
            Long companyId,
            BigDecimal amount,
            String orderId,
            String channelOrderId,
            String awbCode,
            String weight,
            String action,
            String description) {
        WalletAccountEntity account = walletAccountRepository.findByCompanyId(companyId)
                .orElseGet(() -> {
                    WalletAccountEntity created = new WalletAccountEntity();
                    created.setCompanyId(companyId);
                    created.setBalanceAmount(new BigDecimal("10000.00"));
                    created.setUpdatedAt(SandboxUtils.nowIst());
                    return walletAccountRepository.save(created);
                });

        BigDecimal normalizedAmount = amount != null ? amount.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        BigDecimal newBalance = account.getBalanceAmount().subtract(normalizedAmount);
        LocalDateTime now = SandboxUtils.nowIst();
        account.setBalanceAmount(newBalance);
        account.setUpdatedAt(now);
        account = walletAccountRepository.save(account);

        WalletStatementEntity stmt = new WalletStatementEntity();
        stmt.setCompanyId(companyId);
        stmt.setTransactionId("TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());
        stmt.setOrderId(orderId);
        stmt.setChannelOrderId(channelOrderId);
        stmt.setAwbCode(awbCode);
        stmt.setAppliedWeight(weight);
        stmt.setChargedWeight(weight);
        stmt.setBilledWeight(weight);
        stmt.setVolumetricWeight(weight);
        stmt.setEnteredWeight(weight);
        stmt.setAction(action);
        stmt.setCharge(normalizedAmount.toPlainString());
        stmt.setDescription(description);
        stmt.setDebitAmount(normalizedAmount.toPlainString());
        stmt.setCreditAmount("");
        stmt.setBalanceAmount(newBalance.setScale(2, RoundingMode.HALF_UP).toPlainString());
        stmt.setBalanceWeight(0.0);
        stmt.setCanShip(true);
        stmt.setCreatedAt(now);
        walletStatementRepository.save(stmt);

        return persistenceMapper.toDto(account);
    }

    @Transactional(readOnly = true)
    public Page<WalletStatementDto> findStatements(Long companyId, String from, String to, Pageable pageable) {
        return walletStatementRepository.findAll(
                WalletStatementSpecifications.filterStatements(companyId, from, to), pageable)
                .map(persistenceMapper::toDto);
    }

    @Transactional(readOnly = true)
    public long countStatementsByCompanyId(Long companyId) {
        return walletStatementRepository.countByCompanyId(companyId);
    }

    @Transactional
    public WalletStatementDto saveStatement(WalletStatementDto dto) {
        WalletStatementEntity entity = persistenceMapper.toEntity(dto);
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(SandboxUtils.nowIst());
        }
        return persistenceMapper.toDto(walletStatementRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<DiscrepancyDto> findDiscrepancies(Long companyId) {
        return persistenceMapper.toDiscrepancyDtos(discrepancyRepository.findByCompanyIdOrderByIdDesc(companyId));
    }

    @Transactional(readOnly = true)
    public long countDiscrepanciesByCompanyId(Long companyId) {
        return discrepancyRepository.countByCompanyId(companyId);
    }

    @Transactional
    public DiscrepancyDto saveDiscrepancy(DiscrepancyDto dto) {
        DiscrepancyEntity entity = persistenceMapper.toEntity(dto);
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(SandboxUtils.nowIst());
        }
        return persistenceMapper.toDto(discrepancyRepository.save(entity));
    }
}
