package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.ApiUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ApiUserRepository extends JpaRepository<ApiUserEntity, Long> {
    Optional<ApiUserEntity> findByEmailIgnoreCase(String email);
}
