package com.woodmistri.shiprocketmock.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "sr_order_items")
public class OrderItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private OrderEntity order;

    @Column(name = "product_id")
    private Long productId;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(nullable = false, length = 120)
    private String sku;

    @Column(name = "channel_sku", length = 120)
    private String channelSku;

    @Column(name = "channel_order_product_id", length = 100)
    private String channelOrderProductId;

    @Column(nullable = false)
    private int units = 1;

    @Column(name = "selling_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal sellingPrice = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal discount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal tax = BigDecimal.ZERO;

    @Column(length = 50)
    private String hsn;

    @Column(length = 100)
    private String brand;

    @Column(length = 60)
    private String color;

    @Column(length = 60)
    private String size;

    @Column(name = "qc_enable", nullable = false)
    private boolean qcEnable = false;

    @Column(name = "qc_product_name", length = 255)
    private String qcProductName;

    @Column(name = "qc_product_image", length = 500)
    private String qcProductImage;

    @Column(name = "qc_brand", length = 100)
    private String qcBrand;

    @Column(name = "qc_color", length = 60)
    private String qcColor;

    @Column(name = "qc_size", length = 60)
    private String qcSize;

    @Column(name = "qc_serial_no", length = 120)
    private String qcSerialNo;

    @Column(name = "qc_used_check", length = 20)
    private String qcUsedCheck;

    @Column(name = "qc_sealtag_check", length = 20)
    private String qcSealtagCheck;

    @Column(name = "qc_brand_box", length = 100)
    private String qcBrandBox;

    @Column(name = "qc_check_damaged_product", length = 20)
    private String qcCheckDamagedProduct;

    @Column(nullable = false, length = 50)
    private String status = "NEW";

    @Column(nullable = false)
    private boolean mapped = true;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
