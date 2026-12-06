package com.woodmistri.shiprocketmock.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "sr_products")
public class ProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_id", nullable = false)
    private Long companyId;

    @Column(nullable = false, unique = true, length = 120)
    private String sku;

    @Column(length = 50)
    private String hsn;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "category_code", nullable = false, length = 100)
    private String categoryCode = "default";

    @Column(name = "category_name", nullable = false, length = 150)
    private String categoryName = "Default Category";

    @Column(name = "category_tax_code", length = 50)
    private String categoryTaxCode;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(nullable = false)
    private double weight = 0.5;

    @Column(name = "length_cm", nullable = false)
    private double lengthCm = 10.0;

    @Column(name = "width_cm", nullable = false)
    private double widthCm = 10.0;

    @Column(name = "height_cm", nullable = false)
    private double heightCm = 10.0;

    @Column(length = 60)
    private String size;

    @Column(name = "cost_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal costPrice = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal mrp = BigDecimal.ZERO;

    @Column(name = "tax_code", nullable = false, length = 50)
    private String taxCode = "default";

    @Column(name = "low_stock", nullable = false)
    private int lowStock = 0;

    @Column(length = 50)
    private String ean;

    @Column(length = 50)
    private String upc;

    @Column(length = 50)
    private String isbn;

    @Column(length = 60)
    private String color;

    @Column(length = 100)
    private String brand;

    @Column(name = "imei_serialnumber", length = 120)
    private String imeiSerialnumber;

    @Column(nullable = false, length = 30)
    private String status = "ACTIVE";

    @Column(nullable = false, length = 30)
    private String type = "Single";

    @Column(name = "is_combo", nullable = false)
    private int isCombo = 0;

    @Column(name = "total_quantity", nullable = false)
    private int totalQuantity = 0;

    @Column(name = "available_quantity", nullable = false)
    private int availableQuantity = 0;

    @Column(name = "blocked_quantity", nullable = false)
    private int blockedQuantity = 0;

    @Column(name = "qc_enabled", nullable = false)
    private boolean qcEnabled = false;

    @Column(name = "qc_product_image", length = 500)
    private String qcProductImage;

    @Column(name = "qc_brand", length = 100)
    private String qcBrand;

    @Column(name = "qc_brand_box", length = 100)
    private String qcBrandBox;

    @Column(name = "qc_color", length = 60)
    private String qcColor;

    @Column(name = "qc_size", length = 60)
    private String qcSize;

    @Column(name = "qc_serial_no", length = 120)
    private String qcSerialNo;

    @Column(name = "qc_imei", length = 120)
    private String qcImei;

    @Column(name = "qc_check_damaged", nullable = false)
    private boolean qcCheckDamaged = false;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
