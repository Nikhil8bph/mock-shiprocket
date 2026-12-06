package com.woodmistri.shiprocketmock.dtos.common;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InternationalKycDto {
    private Long id;
    private Long companyId;
    private String organizationType;
    private String ipAddress;
    private int documentsCount;
    private String status = "APPROVED";
    private LocalDateTime createdAt;
}
