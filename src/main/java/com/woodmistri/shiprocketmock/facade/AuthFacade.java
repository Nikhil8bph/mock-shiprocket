package com.woodmistri.shiprocketmock.facade;

import com.woodmistri.shiprocketmock.dtos.common.ApiUserDto;
import com.woodmistri.shiprocketmock.dtos.common.AuthTokenDto;
import com.woodmistri.shiprocketmock.entities.ApiUserEntity;
import com.woodmistri.shiprocketmock.entities.AuthTokenEntity;
import com.woodmistri.shiprocketmock.mapper.PersistenceMapper;
import com.woodmistri.shiprocketmock.repo.ApiUserRepository;
import com.woodmistri.shiprocketmock.repo.AuthTokenRepository;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AuthFacade {

    private final ApiUserRepository apiUserRepository;
    private final AuthTokenRepository authTokenRepository;
    private final PersistenceMapper persistenceMapper;

    public Optional<ApiUserDto> findUserByEmail(String email) {
        return apiUserRepository.findByEmailIgnoreCase(email)
                .map(persistenceMapper::toDto);
    }

    @Transactional
    public ApiUserDto saveUser(ApiUserDto dto) {
        ApiUserEntity entity = persistenceMapper.toEntity(dto);
        LocalDateTime now = SandboxUtils.nowIst();
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(now);
        }
        entity.setUpdatedAt(now);
        return persistenceMapper.toDto(apiUserRepository.save(entity));
    }

    @Transactional
    public AuthTokenDto createToken(Long userId, String token, LocalDateTime expiresAt) {
        ApiUserEntity user = apiUserRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("API user not found: " + userId));
        AuthTokenEntity entity = new AuthTokenEntity();
        entity.setUser(user);
        entity.setToken(token);
        entity.setExpiresAt(expiresAt);
        entity.setRevoked(false);
        entity.setCreatedAt(SandboxUtils.nowIst());
        return persistenceMapper.toDto(authTokenRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public Optional<AuthTokenDto> findValidToken(String token) {
        return authTokenRepository.findWithUserByToken(token)
                .filter(t -> !t.isRevoked())
                .filter(t -> t.getExpiresAt().isAfter(SandboxUtils.nowIst()))
                .filter(t -> t.getUser() != null && t.getUser().isActive())
                .map(persistenceMapper::toDto);
    }

    @Transactional
    public boolean revokeToken(String token) {
        Optional<AuthTokenEntity> opt = authTokenRepository.findByToken(token);
        if (opt.isEmpty()) {
            return false;
        }
        AuthTokenEntity entity = opt.get();
        entity.setRevoked(true);
        entity.setRevokedAt(SandboxUtils.nowIst());
        authTokenRepository.save(entity);
        return true;
    }
}
