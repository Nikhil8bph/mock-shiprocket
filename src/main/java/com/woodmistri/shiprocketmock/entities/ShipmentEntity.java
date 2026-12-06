package com.woodmistri.shiprocketmock.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "sr_shipments")
public class ShipmentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private OrderEntity order;

    @Column(name = "company_id", nullable = false)
    private Long companyId;

    @Column(name = "channel_id")
    private Long channelId;

    @Column(name = "awb_code", length = 100)
    private String awbCode;

    @Column(name = "return_awb_code", length = 100)
    private String returnAwbCode;

    @Column(name = "courier_company_id")
    private Long courierCompanyId;

    @Column(name = "courier_name", length = 150)
    private String courierName;

    @Column(nullable = false, length = 50)
    private String status = "NEW";

    @Column(name = "status_code", nullable = false)
    private int statusCode = 1;

    @Column(name = "is_return", nullable = false)
    private int isReturn = 0;

    @Column(name = "is_international", nullable = false)
    private int isInternational = 0;

    @Column(name = "is_hyperlocal", nullable = false)
    private boolean hyperlocal = false;

    @Column(nullable = false)
    private double weight = 0.5;

    @Column(name = "volumetric_weight", nullable = false)
    private double volumetricWeight = 0.5;

    @Column(name = "length_cm", nullable = false)
    private double lengthCm = 10.0;

    @Column(name = "breadth_cm", nullable = false)
    private double breadthCm = 10.0;

    @Column(name = "height_cm", nullable = false)
    private double heightCm = 10.0;

    @Column(nullable = false, length = 60)
    private String dimensions = "10.00x10.00x10.00";

    @Column(nullable = false)
    private int cod = 0;

    @Column(name = "cod_charges", nullable = false, precision = 12, scale = 2)
    private BigDecimal codCharges = BigDecimal.ZERO;

    @Column(name = "freight_charge", nullable = false, precision = 12, scale = 2)
    private BigDecimal freightCharge = BigDecimal.ZERO;

    @Column(name = "invoice_no", length = 100)
    private String invoiceNo;

    @Column(name = "invoice_date")
    private LocalDateTime invoiceDate;

    @Column(name = "invoice_url", length = 500)
    private String invoiceUrl;

    @Column(name = "label_url", length = 500)
    private String labelUrl;

    @Column(name = "manifest_url", length = 500)
    private String manifestUrl;

    @Column(name = "combined_label_invoice_url", length = 500)
    private String combinedLabelInvoiceUrl;

    @Column(name = "manifest_generated", nullable = false)
    private boolean manifestGenerated = false;

    @Column(name = "label_generated", nullable = false)
    private boolean labelGenerated = false;

    @Column(name = "pickup_generated", nullable = false)
    private boolean pickupGenerated = false;

    @Column(name = "pickup_token_number", length = 150)
    private String pickupTokenNumber;

    @Column(name = "pickup_scheduled_date", length = 50)
    private String pickupScheduledDate;

    @Column(name = "awb_assigned_date")
    private LocalDateTime awbAssignedDate;

    @Column(name = "shipped_date")
    private LocalDateTime shippedDate;

    @Column(name = "delivered_date")
    private LocalDateTime deliveredDate;

    @Column(name = "returned_date")
    private LocalDateTime returnedDate;

    @Column(length = 50)
    private String etd;

    @Column(name = "routing_code", length = 100)
    private String routingCode;

    @Column(name = "rto_routing_code", length = 100)
    private String rtoRoutingCode;

    @Column(length = 50)
    private String pod;

    @Column(name = "pod_status", length = 255)
    private String podStatus;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
