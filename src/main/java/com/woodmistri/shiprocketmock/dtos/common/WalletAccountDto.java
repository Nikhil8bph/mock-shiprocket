package com.woodmistri.shiprocketmock.dtos.common;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class WalletAccountDto {
    private Long id;
    private Long companyId;
    private BigDecimal balanceAmount;
    private LocalDateTime updatedAt;
}
