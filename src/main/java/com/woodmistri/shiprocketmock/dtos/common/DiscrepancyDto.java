package com.woodmistri.shiprocketmock.dtos.common;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DiscrepancyDto {
    private Long id;
    private Long companyId;
    private Long orderId;
    private String awbCode;
    private double enteredWeight = 0.5;
    private double chargedWeight = 0.5;
    private BigDecimal discrepancyAmount = BigDecimal.ZERO;
    private String status = "OPEN";
    private String description;
    private LocalDateTime createdAt;
}
