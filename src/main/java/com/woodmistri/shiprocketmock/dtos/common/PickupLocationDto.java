package com.woodmistri.shiprocketmock.dtos.common;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PickupLocationDto {
    private Long id;
    private Long companyId;
    private String pickupLocation;
    private String pickupCode;
    private String name;
    private String email;
    private String phone;
    private String alternatePhone;
    private String address;
    private String address2;
    private String city;
    private String state;
    private String country;
    private String pinCode;
    private String lat;
    private String lng;
    private String gstin;
    private String addressType;
    private String vendorName;
    private Long rtoAddressId;
    private int status = 2;
    private int phoneVerified = 1;
    private int isPrimaryLocation;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
