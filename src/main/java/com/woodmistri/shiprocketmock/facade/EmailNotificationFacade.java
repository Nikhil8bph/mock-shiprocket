package com.woodmistri.shiprocketmock.facade;

import com.woodmistri.shiprocketmock.dtos.common.EmailNotificationDto;
import com.woodmistri.shiprocketmock.entities.EmailNotificationEntity;
import com.woodmistri.shiprocketmock.mapper.PersistenceMapper;
import com.woodmistri.shiprocketmock.repo.EmailNotificationRepository;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class EmailNotificationFacade {

    private final EmailNotificationRepository emailNotificationRepository;
    private final PersistenceMapper persistenceMapper;

    @Transactional
    public EmailNotificationDto save(EmailNotificationDto dto) {
        EmailNotificationEntity entity = persistenceMapper.toEntity(dto);
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(SandboxUtils.nowIst());
        }
        return persistenceMapper.toDto(emailNotificationRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public Page<EmailNotificationDto> findAll(Pageable pageable) {
        return emailNotificationRepository.findAllByOrderByIdDesc(pageable)
                .map(persistenceMapper::toDto);
    }
}
