package com.woodmistri.shiprocketmock.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "sr_tracking_activities")
public class TrackingActivityEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "shipment_id", nullable = false)
    private Long shipmentId;

    @Column(name = "awb_code", length = 100)
    private String awbCode;

    @Column(name = "activity_date", nullable = false, length = 50)
    private String activityDate;

    @Column(name = "status_code", nullable = false, length = 30)
    private String statusCode;

    @Column(name = "sr_status", nullable = false, length = 20)
    private String srStatus;

    @Column(name = "sr_status_label", nullable = false, length = 100)
    private String srStatusLabel;

    @Column(nullable = false, length = 500)
    private String activity;

    @Column(nullable = false, length = 255)
    private String location;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
