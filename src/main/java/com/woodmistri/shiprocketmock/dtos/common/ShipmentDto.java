package com.woodmistri.shiprocketmock.dtos.common;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ShipmentDto {
    private Long id;
    private Long orderId;
    private Long companyId;
    private Long channelId;
    private String awbCode;
    private String returnAwbCode;
    private Long courierCompanyId;
    private String courierName;
    private String status = "NEW";
    private int statusCode = 1;
    private int isReturn;
    private int isInternational;
    private boolean hyperlocal;
    private double weight = 0.5;
    private double volumetricWeight = 0.5;
    private double lengthCm = 10.0;
    private double breadthCm = 10.0;
    private double heightCm = 10.0;
    private String dimensions = "10.00x10.00x10.00";
    private int cod;
    private BigDecimal codCharges = BigDecimal.ZERO;
    private BigDecimal freightCharge = BigDecimal.ZERO;
    private String invoiceNo;
    private LocalDateTime invoiceDate;
    private String invoiceUrl;
    private String labelUrl;
    private String manifestUrl;
    private String combinedLabelInvoiceUrl;
    private boolean manifestGenerated;
    private boolean labelGenerated;
    private boolean pickupGenerated;
    private String pickupTokenNumber;
    private String pickupScheduledDate;
    private LocalDateTime awbAssignedDate;
    private LocalDateTime shippedDate;
    private LocalDateTime deliveredDate;
    private LocalDateTime returnedDate;
    private String etd;
    private String routingCode;
    private String rtoRoutingCode;
    private String pod;
    private String podStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
