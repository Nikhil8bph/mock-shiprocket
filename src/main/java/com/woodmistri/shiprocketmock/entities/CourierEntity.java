package com.woodmistri.shiprocketmock.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "sr_couriers")
public class CourierEntity {

    @Id
    private Long id;

    @Column(name = "base_courier_id", nullable = false)
    private Long baseCourierId;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(name = "master_company", nullable = false, length = 150)
    private String masterCompany;

    @Column(name = "min_weight", nullable = false)
    private double minWeight = 0.5;

    @Column(nullable = false)
    private int type = 1;

    @Column(nullable = false)
    private int status = 1;

    @Column(name = "courier_type", nullable = false)
    private int courierType = 0;

    @Column(name = "service_type", nullable = false)
    private int serviceType = 1;

    @Column(nullable = false)
    private int mode = 0;

    @Column(name = "is_hyperlocal", nullable = false)
    private boolean hyperlocal = false;

    @Column(name = "is_international", nullable = false)
    private boolean international = false;

    @Column(name = "is_surface", nullable = false)
    private boolean surface = true;

    @Column(name = "is_document", nullable = false)
    private boolean document = false;

    @Column(name = "is_reverse", nullable = false)
    private boolean reverse = false;

    @Column(name = "qc_enabled", nullable = false)
    private boolean qcEnabled = true;

    @Column(name = "base_freight_charge", nullable = false, precision = 12, scale = 2)
    private BigDecimal baseFreightCharge;

    @Column(name = "cod_charge", nullable = false, precision = 12, scale = 2)
    private BigDecimal codCharge;

    @Column(name = "estimated_days", nullable = false, length = 30)
    private String estimatedDays;

    @Column(name = "etd_hours", nullable = false)
    private int etdHours;

    @Column(name = "realtime_tracking", nullable = false, length = 50)
    private String realtimeTracking;

    @Column(name = "call_before_delivery", nullable = false, length = 50)
    private String callBeforeDelivery;

    @Column(name = "pod_available", nullable = false, length = 50)
    private String podAvailable;

    @Column(name = "activated_date", nullable = false, length = 30)
    private String activatedDate;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
