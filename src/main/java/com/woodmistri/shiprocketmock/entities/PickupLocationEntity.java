package com.woodmistri.shiprocketmock.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "sr_pickup_locations")
public class PickupLocationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_id", nullable = false)
    private Long companyId;

    @Column(name = "pickup_location", nullable = false, length = 150)
    private String pickupLocation;

    @Column(name = "pickup_code", nullable = false, length = 100)
    private String pickupCode;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 191)
    private String email;

    @Column(nullable = false, length = 30)
    private String phone;

    @Column(name = "alternate_phone", length = 30)
    private String alternatePhone;

    @Column(nullable = false, length = 255)
    private String address;

    @Column(name = "address_2", length = 255)
    private String address2;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 100)
    private String state;

    @Column(nullable = false, length = 100)
    private String country;

    @Column(name = "pin_code", nullable = false, length = 20)
    private String pinCode;

    @Column(length = 40)
    private String lat;

    @Column(length = 40)
    private String lng;

    @Column(length = 40)
    private String gstin;

    @Column(name = "address_type", length = 50)
    private String addressType;

    @Column(name = "vendor_name", length = 150)
    private String vendorName;

    @Column(name = "rto_address_id")
    private Long rtoAddressId;

    @Column(nullable = false)
    private int status = 2;

    @Column(name = "phone_verified", nullable = false)
    private int phoneVerified = 1;

    @Column(name = "is_primary_location", nullable = false)
    private int isPrimaryLocation = 0;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
