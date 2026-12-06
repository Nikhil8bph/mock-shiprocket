package com.woodmistri.shiprocketmock.dtos.common;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ListingDto {
    private Long id;
    private Long companyId;
    private Long productId;
    private Long channelId;
    private String channelName = "CUSTOM";
    private String baseChannelCode = "CS";
    private String title;
    private String imageUrl;
    private BigDecimal price = BigDecimal.ZERO;
    private int quantity;
    private String sku;
    private String channelSku;
    private String channelProductId;
    private int inventory;
    private String categoryName;
    private String syncedOn = "Never Synced";
    private boolean mapped;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
