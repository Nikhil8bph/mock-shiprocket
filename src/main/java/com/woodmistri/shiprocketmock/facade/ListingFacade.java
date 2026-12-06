package com.woodmistri.shiprocketmock.facade;

import com.woodmistri.shiprocketmock.dtos.common.ListingDto;
import com.woodmistri.shiprocketmock.entities.ListingEntity;
import com.woodmistri.shiprocketmock.mapper.PersistenceMapper;
import com.woodmistri.shiprocketmock.repo.ListingRepository;
import com.woodmistri.shiprocketmock.repo.ListingSpecifications;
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
public class ListingFacade {

    private final ListingRepository listingRepository;
    private final PersistenceMapper persistenceMapper;

    @Transactional(readOnly = true)
    public Page<ListingDto> searchListings(Long companyId, String filterBy, String filter, Pageable pageable) {
        return listingRepository.findAll(ListingSpecifications.filterListings(companyId, filterBy, filter), pageable)
                .map(persistenceMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<ListingDto> findByCompanyIdAndId(Long companyId, Long id) {
        return listingRepository.findByCompanyIdAndId(companyId, id).map(persistenceMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<ListingDto> findByCompanyIdAndMapped(Long companyId, boolean mapped) {
        return persistenceMapper.toListingDtos(listingRepository.findByCompanyIdAndMapped(companyId, mapped));
    }

    @Transactional(readOnly = true)
    public long countAll() {
        return listingRepository.count();
    }

    @Transactional
    public ListingDto save(ListingDto dto) {
        ListingEntity entity = persistenceMapper.toEntity(dto);
        LocalDateTime now = SandboxUtils.nowIst();
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(now);
        }
        entity.setUpdatedAt(now);
        return persistenceMapper.toDto(listingRepository.save(entity));
    }
}
