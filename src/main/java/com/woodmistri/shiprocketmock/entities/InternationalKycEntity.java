package com.woodmistri.shiprocketmock.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "sr_international_kyc")
public class InternationalKycEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_id", nullable = false)
    private Long companyId;

    @Column(name = "organization_type", nullable = false, length = 100)
    private String organizationType;

    @Column(name = "ip_address", length = 100)
    private String ipAddress;

    @Column(name = "documents_count", nullable = false)
    private int documentsCount = 0;

    @Column(nullable = false, length = 50)
    private String status = "APPROVED";

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
