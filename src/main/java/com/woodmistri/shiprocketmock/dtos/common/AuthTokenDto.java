package com.woodmistri.shiprocketmock.dtos.common;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AuthTokenDto {
    private Long id;
    private ApiUserDto user;
    private String token;
    private LocalDateTime expiresAt;
    private boolean revoked;
    private LocalDateTime revokedAt;
    private LocalDateTime createdAt;
}
