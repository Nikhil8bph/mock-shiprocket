package com.woodmistri.shiprocketmock.dtos.common;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TrackingActivityDto {
    private Long id;
    private Long shipmentId;
    private String awbCode;
    private String activityDate;
    private String statusCode;
    private String srStatus;
    private String srStatusLabel;
    private String activity;
    private String location;
    private LocalDateTime createdAt;
}
