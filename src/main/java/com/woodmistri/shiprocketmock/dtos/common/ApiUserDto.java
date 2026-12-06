package com.woodmistri.shiprocketmock.dtos.common;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ApiUserDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String passwordHash;
    private Long companyId;
    private String companyName;
    private boolean channelCreationAllowed;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
