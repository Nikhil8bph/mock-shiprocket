package com.woodmistri.shiprocketmock.dtos.common;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BankDetailDto {
    private Long id;
    private Long companyId;
    private String bankAccountType;
    private String beneficiaryName;
    private String bankIfscCode;
    private String bankAccountNumber;
    private String status = "VERIFIED";
    private LocalDateTime createdAt;
}
