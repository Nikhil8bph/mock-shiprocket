package com.woodmistri.shiprocketmock.dtos.common;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CourierDto {
    private Long id;
    private Long baseCourierId;
    private String name;
    private String masterCompany;
    private double minWeight = 0.5;
    private int type = 1;
    private int status = 1;
    private int courierType;
    private int serviceType = 1;
    private int mode;
    private boolean hyperlocal;
    private boolean international;
    private boolean surface = true;
    private boolean document;
    private boolean reverse;
    private boolean qcEnabled = true;
    private BigDecimal baseFreightCharge;
    private BigDecimal codCharge;
    private String estimatedDays;
    private int etdHours;
    private String realtimeTracking;
    private String callBeforeDelivery;
    private String podAvailable;
    private String activatedDate;
    private LocalDateTime createdAt;
}
