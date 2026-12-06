package com.woodmistri.shiprocketmock.dtos.common;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WalletStatementDto {
    private Long id;
    private Long companyId;
    private String transactionId;
    private String orderId;
    private String channelOrderId;
    private String awbCode;
    private String returnAwbCode;
    private String appliedWeight;
    private String chargedWeight;
    private String billedWeight;
    private String action;
    private String charge;
    private String description;
    private String debitAmount;
    private String creditAmount;
    private String balanceAmount;
    private double balanceWeight;
    private String volumetricWeight;
    private String enteredWeight;
    private boolean canShip = true;
    private LocalDateTime createdAt;
}
