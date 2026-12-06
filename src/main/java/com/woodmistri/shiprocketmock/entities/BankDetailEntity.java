package com.woodmistri.shiprocketmock.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "sr_bank_details")
public class BankDetailEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_id", nullable = false)
    private Long companyId;

    @Column(name = "bank_account_type", nullable = false, length = 50)
    private String bankAccountType;

    @Column(name = "beneficiary_name", nullable = false, length = 150)
    private String beneficiaryName;

    @Column(name = "bank_ifsc_code", nullable = false, length = 30)
    private String bankIfscCode;

    @Column(name = "bank_account_number", nullable = false, length = 50)
    private String bankAccountNumber;

    @Column(nullable = false, length = 50)
    private String status = "VERIFIED";

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
