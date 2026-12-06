package com.woodmistri.shiprocketmock.dtos.common;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProductDto {
    private Long id;
    private Long companyId;
    private String sku;
    private String hsn;
    private String name;
    private String description;
    private String categoryCode = "default";
    private String categoryName = "Default Category";
    private String categoryTaxCode;
    private String imageUrl;
    private double weight = 0.5;
    private double lengthCm = 10.0;
    private double widthCm = 10.0;
    private double heightCm = 10.0;
    private String size;
    private BigDecimal costPrice = BigDecimal.ZERO;
    private BigDecimal mrp = BigDecimal.ZERO;
    private String taxCode = "default";
    private int lowStock;
    private String ean;
    private String upc;
    private String isbn;
    private String color;
    private String brand;
    private String imeiSerialnumber;
    private String status = "ACTIVE";
    private String type = "Single";
    private int isCombo;
    private int totalQuantity;
    private int availableQuantity;
    private int blockedQuantity;
    private boolean qcEnabled;
    private String qcProductImage;
    private String qcBrand;
    private String qcBrandBox;
    private String qcColor;
    private String qcSize;
    private String qcSerialNo;
    private String qcImei;
    private boolean qcCheckDamaged;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
