package com.woodmistri.shiprocketmock.dtos.common;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class NdrCaseDto {
    private Long id;
    private Long shipmentId;
    private Long orderId;
    private String awbCode;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private String customerAddress;
    private String customerAddress2;
    private String customerCity;
    private String customerState;
    private String customerPincode;
    private String paymentStatus = "1";
    private String status = "UNDELIVERED";
    private int statusCode = 36;
    private String paymentMethod = "prepaid";
    private String reason;
    private int attempts = 1;
    private String ndrRaisedAt;
    private String courier;
    private String escalationStatus = "N/A";
    private String productName;
    private String productPrice;
    private Long shipmentChannelId;
    private String deliveredDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<NdrHistoryDto> history = new ArrayList<>();
}
