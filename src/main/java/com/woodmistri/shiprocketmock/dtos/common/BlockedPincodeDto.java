package com.woodmistri.shiprocketmock.dtos.common;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BlockedPincodeDto {
    private Long id;
    private Long companyId;
    private String pincode;
    private boolean blocked = true;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
