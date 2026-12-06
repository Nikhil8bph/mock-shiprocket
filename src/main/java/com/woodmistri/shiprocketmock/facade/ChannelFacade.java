package com.woodmistri.shiprocketmock.facade;

import com.woodmistri.shiprocketmock.dtos.common.ChannelDto;
import com.woodmistri.shiprocketmock.entities.ChannelEntity;
import com.woodmistri.shiprocketmock.mapper.PersistenceMapper;
import com.woodmistri.shiprocketmock.repo.ChannelRepository;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ChannelFacade {

    private final ChannelRepository channelRepository;
    private final PersistenceMapper persistenceMapper;

    @Transactional(readOnly = true)
    public List<ChannelDto> findByCompanyId(Long companyId) {
        return persistenceMapper.toChannelDtos(channelRepository.findByCompanyIdOrderByIdAsc(companyId));
    }

    @Transactional(readOnly = true)
    public Optional<ChannelDto> findByCompanyIdAndId(Long companyId, Long id) {
        return channelRepository.findByCompanyIdAndId(companyId, id).map(persistenceMapper::toDto);
    }

    @Transactional(readOnly = true)
    public boolean existsByCompanyIdAndName(Long companyId, String name) {
        return channelRepository.existsByCompanyIdAndNameIgnoreCase(companyId, name);
    }

    @Transactional(readOnly = true)
    public long countByCompanyId(Long companyId) {
        return channelRepository.countByCompanyId(companyId);
    }

    @Transactional
    public ChannelDto save(ChannelDto dto) {
        ChannelEntity entity = persistenceMapper.toEntity(dto);
        LocalDateTime now = SandboxUtils.nowIst();
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(now);
        }
        entity.setUpdatedAt(now);
        return persistenceMapper.toDto(channelRepository.save(entity));
    }
}
