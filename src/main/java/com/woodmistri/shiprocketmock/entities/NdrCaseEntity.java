package com.woodmistri.shiprocketmock.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "sr_ndr_cases")
public class NdrCaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "shipment_id", nullable = false)
    private Long shipmentId;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "awb_code", nullable = false, length = 100)
    private String awbCode;

    @Column(name = "customer_name", nullable = false, length = 150)
    private String customerName;

    @Column(name = "customer_email", length = 191)
    private String customerEmail;

    @Column(name = "customer_phone", length = 30)
    private String customerPhone;

    @Column(name = "customer_address", length = 255)
    private String customerAddress;

    @Column(name = "customer_address_2", length = 255)
    private String customerAddress2;

    @Column(name = "customer_city", length = 100)
    private String customerCity;

    @Column(name = "customer_state", length = 100)
    private String customerState;

    @Column(name = "customer_pincode", length = 20)
    private String customerPincode;

    @Column(name = "payment_status", nullable = false, length = 20)
    private String paymentStatus = "1";

    @Column(nullable = false, length = 50)
    private String status = "UNDELIVERED";

    @Column(name = "status_code", nullable = false)
    private int statusCode = 36;

    @Column(name = "payment_method", nullable = false, length = 30)
    private String paymentMethod = "prepaid";

    @Column(nullable = false, length = 255)
    private String reason;

    @Column(nullable = false)
    private int attempts = 1;

    @Column(name = "ndr_raised_at", nullable = false, length = 50)
    private String ndrRaisedAt;

    @Column(nullable = false, length = 150)
    private String courier;

    @Column(name = "escalation_status", nullable = false, length = 50)
    private String escalationStatus = "N/A";

    @Column(name = "product_name", length = 255)
    private String productName;

    @Column(name = "product_price", length = 40)
    private String productPrice;

    @Column(name = "shipment_channel_id")
    private Long shipmentChannelId;

    @Column(name = "delivered_date", length = 50)
    private String deliveredDate;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "ndrCase", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<NdrHistoryEntity> history = new ArrayList<>();
}
