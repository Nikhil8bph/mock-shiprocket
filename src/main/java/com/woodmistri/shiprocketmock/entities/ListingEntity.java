package com.woodmistri.shiprocketmock.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "sr_listings")
public class ListingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_id", nullable = false)
    private Long companyId;

    @Column(name = "product_id")
    private Long productId;

    @Column(name = "channel_id", nullable = false)
    private Long channelId;

    @Column(name = "channel_name", nullable = false, length = 100)
    private String channelName = "CUSTOM";

    @Column(name = "base_channel_code", nullable = false, length = 30)
    private String baseChannelCode = "CS";

    @Column(nullable = false, length = 255)
    private String title;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price = BigDecimal.ZERO;

    @Column(nullable = false)
    private int quantity = 0;

    @Column(nullable = false, length = 120)
    private String sku;

    @Column(name = "channel_sku", nullable = false, length = 120)
    private String channelSku;

    @Column(name = "channel_product_id", length = 120)
    private String channelProductId;

    @Column(nullable = false)
    private int inventory = 0;

    @Column(name = "category_name", length = 150)
    private String categoryName;

    @Column(name = "synced_on", nullable = false, length = 60)
    private String syncedOn = "Never Synced";

    @Column(nullable = false)
    private boolean mapped = false;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
