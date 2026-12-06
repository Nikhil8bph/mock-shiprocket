package com.woodmistri.shiprocketmock.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "sr_channels")
public class ChannelEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_id", nullable = false)
    private Long companyId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "brand_name", length = 100)
    private String brandName;

    @Column(name = "base_channel_code", nullable = false, length = 30)
    private String baseChannelCode = "CS";

    @Column(name = "base_channel_name", nullable = false, length = 100)
    private String baseChannelName = "MANUAL";

    @Column(nullable = false, length = 30)
    private String status = "Active";

    @Column(name = "status_code", nullable = false)
    private int statusCode = 1;

    @Column(nullable = false)
    private int connection = 1;

    @Column(name = "orders_sync", nullable = false)
    private int ordersSync = 0;

    @Column(name = "inventory_sync", nullable = false)
    private int inventorySync = 1;

    @Column(name = "catalog_sync", nullable = false)
    private int catalogSync = 1;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
