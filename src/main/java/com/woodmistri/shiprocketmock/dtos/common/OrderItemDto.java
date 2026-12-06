package com.woodmistri.shiprocketmock.dtos.common;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderItemDto {
    private Long id;
    private Long productId;
    private String name;
    private String sku;
    private String channelSku;
    private String channelOrderProductId;
    private int units = 1;
    private BigDecimal sellingPrice = BigDecimal.ZERO;
    private BigDecimal discount = BigDecimal.ZERO;
    private BigDecimal tax = BigDecimal.ZERO;
    private String hsn;
    private String brand;
    private String color;
    private String size;
    private boolean qcEnable;
    private String qcProductName;
    private String qcProductImage;
    private String qcBrand;
    private String qcColor;
    private String qcSize;
    private String qcSerialNo;
    private String qcUsedCheck;
    private String qcSealtagCheck;
    private String qcBrandBox;
    private String qcCheckDamagedProduct;
    private String status = "NEW";
    private boolean mapped = true;
    private LocalDateTime createdAt;
}
