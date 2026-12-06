package com.woodmistri.shiprocketmock.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "sr_discrepancies")
public class DiscrepancyEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_id", nullable = false)
    private Long companyId;

    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "awb_code", length = 100)
    private String awbCode;

    @Column(name = "entered_weight", nullable = false)
    private double enteredWeight = 0.5;

    @Column(name = "charged_weight", nullable = false)
    private double chargedWeight = 0.5;

    @Column(name = "discrepancy_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal discrepancyAmount = BigDecimal.ZERO;

    @Column(nullable = false, length = 50)
    private String status = "OPEN";

    @Column(length = 255)
    private String description;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
