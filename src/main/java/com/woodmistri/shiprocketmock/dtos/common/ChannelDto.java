package com.woodmistri.shiprocketmock.dtos.common;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ChannelDto {
    private Long id;
    private Long companyId;
    private String name;
    private String brandName;
    private String baseChannelCode = "CS";
    private String baseChannelName = "MANUAL";
    private String status = "Active";
    private int statusCode = 1;
    private int connection = 1;
    private int ordersSync;
    private int inventorySync = 1;
    private int catalogSync = 1;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
