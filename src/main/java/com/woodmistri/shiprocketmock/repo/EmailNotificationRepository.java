package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.EmailNotificationEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmailNotificationRepository extends JpaRepository<EmailNotificationEntity, Long> {
    Page<EmailNotificationEntity> findAllByOrderByIdDesc(Pageable pageable);
}
