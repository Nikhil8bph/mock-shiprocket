package com.woodmistri.shiprocketmock.repo;

import com.woodmistri.shiprocketmock.entities.AuthTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface AuthTokenRepository extends JpaRepository<AuthTokenEntity, Long> {

    @Query("SELECT t FROM AuthTokenEntity t JOIN FETCH t.user WHERE t.token = :token")
    Optional<AuthTokenEntity> findWithUserByToken(String token);

    Optional<AuthTokenEntity> findByToken(String token);
}
