package com.woodmistri.shiprocketmock.service;

import com.woodmistri.shiprocketmock.config.SandboxProperties;
import com.woodmistri.shiprocketmock.dtos.common.ApiUserDto;
import com.woodmistri.shiprocketmock.dtos.request.LoginRequest;
import com.woodmistri.shiprocketmock.dtos.response.LoginResponse;
import com.woodmistri.shiprocketmock.dtos.response.MessageResponse;
import com.woodmistri.shiprocketmock.exception.UnauthorizedApiException;
import com.woodmistri.shiprocketmock.facade.AuthFacade;
import com.woodmistri.shiprocketmock.mapper.ApiMapper;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import com.woodmistri.shiprocketmock.validation.ShiprocketValidation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthFacade authFacade;
    private final ApiMapper apiMapper;
    private final PasswordEncoder passwordEncoder;
    private final SandboxProperties sandboxProperties;

    @Transactional
    public LoginResponse login(LoginRequest request) {
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        ShiprocketValidation.requireNonBlank(request != null ? request.getEmail() : null, "email", errors);
        ShiprocketValidation.requireNonBlank(request != null ? request.getPassword() : null, "password", errors);
        ShiprocketValidation.throwIfAny(errors);

        ApiUserDto user = authFacade.findUserByEmail(request.getEmail().trim())
                .orElseThrow(() -> new UnauthorizedApiException("Invalid email or password."));

        if (!user.isActive() || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedApiException("Invalid email or password.");
        }

        String token = SandboxUtils.generateJwtLikeToken();
        LocalDateTime expiresAt = SandboxUtils.nowIst().plusHours(sandboxProperties.getAuth().getTokenTtlHours());
        authFacade.createToken(user.getId(), token, expiresAt);

        return apiMapper.toLoginResponse(user, token);
    }

    @Transactional
    public MessageResponse logout(AuthUserPrincipal principal) {
        if (principal != null && principal.getRawToken() != null) {
            authFacade.revokeToken(principal.getRawToken());
        }
        return MessageResponse.builder()
                .message("Logged out successfully!")
                .build();
    }
}
