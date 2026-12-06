package com.woodmistri.shiprocketmock.facade;

import com.woodmistri.shiprocketmock.dtos.common.BlockedPincodeDto;
import com.woodmistri.shiprocketmock.dtos.common.CourierDto;
import com.woodmistri.shiprocketmock.entities.BlockedPincodeEntity;
import com.woodmistri.shiprocketmock.mapper.PersistenceMapper;
import com.woodmistri.shiprocketmock.repo.BlockedPincodeRepository;
import com.woodmistri.shiprocketmock.repo.CourierRepository;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CourierFacade {

    private final CourierRepository courierRepository;
    private final BlockedPincodeRepository blockedPincodeRepository;
    private final PersistenceMapper persistenceMapper;

    @Transactional(readOnly = true)
    public List<CourierDto> findAllCouriers() {
        return persistenceMapper.toCourierDtos(courierRepository.findAllByOrderByIdAsc());
    }

    @Transactional(readOnly = true)
    public List<CourierDto> findActiveCouriers() {
        return persistenceMapper.toCourierDtos(courierRepository.findByStatusOrderByIdAsc(1));
    }

    @Transactional(readOnly = true)
    public Optional<CourierDto> findCourierById(Long id) {
        return courierRepository.findById(id).map(persistenceMapper::toDto);
    }

    @Transactional(readOnly = true)
    public boolean isPincodeBlocked(Long companyId, String pincode) {
        if (pincode == null || pincode.isBlank()) {
            return false;
        }
        return blockedPincodeRepository.existsByCompanyIdAndPincodeAndBlockedTrue(companyId, pincode.trim());
    }

    @Transactional
    public void upsertBlockedPincode(Long companyId, String pincode, boolean blocked) {
        LocalDateTime now = SandboxUtils.nowIst();
        BlockedPincodeEntity entity = blockedPincodeRepository.findByCompanyIdAndPincode(companyId, pincode)
                .orElseGet(() -> {
                    BlockedPincodeEntity created = new BlockedPincodeEntity();
                    created.setCompanyId(companyId);
                    created.setPincode(pincode);
                    created.setCreatedAt(now);
                    return created;
                });
        entity.setBlocked(blocked);
        entity.setUpdatedAt(now);
        blockedPincodeRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public Page<BlockedPincodeDto> getBlockedPincodes(Long companyId, Pageable pageable) {
        return blockedPincodeRepository.findByCompanyIdAndBlockedTrueOrderByPincodeAsc(companyId, pageable)
                .map(persistenceMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<BlockedPincodeDto> searchBlockedPincodesByPrefix(Long companyId, String prefix) {
        return persistenceMapper.toBlockedPincodeDtos(
                blockedPincodeRepository.findByCompanyIdAndBlockedTrueAndPincodeStartingWithOrderByPincodeAsc(companyId, prefix));
    }

    @Transactional(readOnly = true)
    public List<BlockedPincodeDto> findAllBlockedPincodes(Long companyId) {
        return persistenceMapper.toBlockedPincodeDtos(
                blockedPincodeRepository.findByCompanyIdAndBlockedTrueOrderByPincodeAsc(companyId));
    }
}
