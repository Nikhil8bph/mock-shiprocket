package com.woodmistri.shiprocketmock.facade;

import com.woodmistri.shiprocketmock.dtos.common.PickupLocationDto;
import com.woodmistri.shiprocketmock.entities.PickupLocationEntity;
import com.woodmistri.shiprocketmock.mapper.PersistenceMapper;
import com.woodmistri.shiprocketmock.repo.PickupLocationRepository;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PickupLocationFacade {

    private final PickupLocationRepository pickupLocationRepository;
    private final PersistenceMapper persistenceMapper;

    @Transactional(readOnly = true)
    public List<PickupLocationDto> findByCompanyId(Long companyId) {
        return persistenceMapper.toPickupLocationDtos(
                pickupLocationRepository.findByCompanyIdOrderByIsPrimaryLocationDescIdAsc(companyId));
    }

    @Transactional(readOnly = true)
    public Optional<PickupLocationDto> findByCompanyIdAndName(Long companyId, String name) {
        Optional<PickupLocationEntity> byName = pickupLocationRepository.findByCompanyIdAndPickupLocationIgnoreCase(companyId, name);
        if (byName.isPresent()) {
            return byName.map(persistenceMapper::toDto);
        }
        return pickupLocationRepository.findByCompanyIdAndPickupCodeIgnoreCase(companyId, name)
                .map(persistenceMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<PickupLocationDto> findByCompanyIdAndId(Long companyId, Long id) {
        return pickupLocationRepository.findByCompanyIdAndId(companyId, id)
                .map(persistenceMapper::toDto);
    }

    @Transactional
    public PickupLocationDto save(PickupLocationDto dto) {
        PickupLocationEntity entity = persistenceMapper.toEntity(dto);
        LocalDateTime now = SandboxUtils.nowIst();
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(now);
        }
        entity.setUpdatedAt(now);
        PickupLocationEntity saved = pickupLocationRepository.save(entity);
        if (saved.getRtoAddressId() == null) {
            saved.setRtoAddressId(saved.getId());
            saved = pickupLocationRepository.save(saved);
        }
        return persistenceMapper.toDto(saved);
    }
}
