package com.woodmistri.shiprocketmock.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "sr_orders")
public class OrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_id", nullable = false)
    private Long companyId;

    @Column(name = "channel_id")
    private Long channelId;

    @Column(name = "channel_name", nullable = false, length = 100)
    private String channelName = "CUSTOM";

    @Column(name = "base_channel_code", nullable = false, length = 30)
    private String baseChannelCode = "CS";

    @Column(name = "channel_order_id", nullable = false, length = 100)
    private String channelOrderId;

    @Column(name = "order_date", nullable = false, length = 50)
    private String orderDate;

    @Column(name = "pickup_location", length = 150)
    private String pickupLocation;

    @Column(name = "pickup_location_id")
    private Long pickupLocationId;

    @Column(length = 500)
    private String comment;

    @Column(name = "reseller_name", length = 150)
    private String resellerName;

    @Column(name = "company_name", length = 150)
    private String companyName;

    @Column(name = "billing_customer_name", length = 150)
    private String billingCustomerName;

    @Column(name = "billing_last_name", length = 150)
    private String billingLastName;

    @Column(name = "billing_address", length = 255)
    private String billingAddress;

    @Column(name = "billing_address_2", length = 255)
    private String billingAddress2;

    @Column(name = "billing_isd_code", length = 20)
    private String billingIsdCode;

    @Column(name = "billing_city", length = 100)
    private String billingCity;

    @Column(name = "billing_pincode", length = 20)
    private String billingPincode;

    @Column(name = "billing_state", length = 100)
    private String billingState;

    @Column(name = "billing_country", length = 100)
    private String billingCountry;

    @Column(name = "billing_email", length = 191)
    private String billingEmail;

    @Column(name = "billing_phone", length = 30)
    private String billingPhone;

    @Column(name = "billing_alternate_phone", length = 30)
    private String billingAlternatePhone;

    @Column(name = "shipping_is_billing", nullable = false)
    private boolean shippingIsBilling = true;

    @Column(name = "shipping_customer_name", length = 150)
    private String shippingCustomerName;

    @Column(name = "shipping_last_name", length = 150)
    private String shippingLastName;

    @Column(name = "shipping_address", length = 255)
    private String shippingAddress;

    @Column(name = "shipping_address_2", length = 255)
    private String shippingAddress2;

    @Column(name = "shipping_isd_code", length = 20)
    private String shippingIsdCode;

    @Column(name = "shipping_city", length = 100)
    private String shippingCity;

    @Column(name = "shipping_pincode", length = 20)
    private String shippingPincode;

    @Column(name = "shipping_state", length = 100)
    private String shippingState;

    @Column(name = "shipping_country", length = 100)
    private String shippingCountry;

    @Column(name = "shipping_email", length = 191)
    private String shippingEmail;

    @Column(name = "shipping_phone", length = 30)
    private String shippingPhone;

    @Column(name = "pickup_customer_name", length = 150)
    private String pickupCustomerName;

    @Column(name = "pickup_last_name", length = 150)
    private String pickupLastName;

    @Column(name = "pickup_address", length = 255)
    private String pickupAddress;

    @Column(name = "pickup_address_2", length = 255)
    private String pickupAddress2;

    @Column(name = "pickup_city", length = 100)
    private String pickupCity;

    @Column(name = "pickup_state", length = 100)
    private String pickupState;

    @Column(name = "pickup_country", length = 100)
    private String pickupCountry;

    @Column(name = "pickup_pincode", length = 20)
    private String pickupPincode;

    @Column(name = "pickup_email", length = 191)
    private String pickupEmail;

    @Column(name = "pickup_phone", length = 30)
    private String pickupPhone;

    @Column(name = "pickup_isd_code", length = 20)
    private String pickupIsdCode;

    @Column(name = "payment_method", nullable = false, length = 30)
    private String paymentMethod;

    @Column(name = "shipping_charges", nullable = false, precision = 12, scale = 2)
    private BigDecimal shippingCharges = BigDecimal.ZERO;

    @Column(name = "giftwrap_charges", nullable = false, precision = 12, scale = 2)
    private BigDecimal giftwrapCharges = BigDecimal.ZERO;

    @Column(name = "transaction_charges", nullable = false, precision = 12, scale = 2)
    private BigDecimal transactionCharges = BigDecimal.ZERO;

    @Column(name = "total_discount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalDiscount = BigDecimal.ZERO;

    @Column(name = "sub_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal subTotal = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal tax = BigDecimal.ZERO;

    @Column(name = "length_cm", nullable = false)
    private double lengthCm = 10.0;

    @Column(name = "breadth_cm", nullable = false)
    private double breadthCm = 10.0;

    @Column(name = "height_cm", nullable = false)
    private double heightCm = 10.0;

    @Column(name = "weight_kg", nullable = false)
    private double weightKg = 0.5;

    @Column(name = "ewaybill_no", length = 100)
    private String ewaybillNo;

    @Column(name = "customer_gstin", length = 50)
    private String customerGstin;

    @Column(name = "invoice_number", length = 100)
    private String invoiceNumber;

    @Column(name = "order_type", length = 50)
    private String orderType;

    @Column(name = "is_document", nullable = false)
    private int isDocument = 0;

    @Column(name = "is_international", nullable = false)
    private int isInternational = 0;

    @Column(name = "is_return", nullable = false)
    private boolean returnOrder = false;

    @Column(name = "is_exchange", nullable = false)
    private boolean exchangeOrder = false;

    @Column(name = "is_fbs", nullable = false)
    private int isFbs = 0;

    @Column(name = "fulfillment_status", length = 60)
    private String fulfillmentStatus;

    @Column(name = "return_reason", length = 255)
    private String returnReason;

    @Column(nullable = false, length = 10)
    private String currency = "INR";

    @Column(nullable = false, length = 50)
    private String status = "NEW";

    @Column(name = "sub_status", length = 50)
    private String subStatus;

    @Column(name = "status_code", nullable = false)
    private int statusCode = 1;

    @Column(name = "master_status", length = 50)
    private String masterStatus;

    @Column(nullable = false, length = 30)
    private String sla = "2 days";

    @Column(name = "shipping_method", nullable = false, length = 30)
    private String shippingMethod = "SR";

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItemEntity> items = new ArrayList<>();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<ShipmentEntity> shipments = new ArrayList<>();
}
