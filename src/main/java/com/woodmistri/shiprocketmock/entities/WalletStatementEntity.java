package com.woodmistri.shiprocketmock.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "sr_wallet_statements")
public class WalletStatementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_id", nullable = false)
    private Long companyId;

    @Column(name = "transaction_id", nullable = false, length = 100)
    private String transactionId;

    @Column(name = "order_id", length = 100)
    private String orderId;

    @Column(name = "channel_order_id", length = 100)
    private String channelOrderId;

    @Column(name = "awb_code", length = 100)
    private String awbCode;

    @Column(name = "return_awb_code", length = 100)
    private String returnAwbCode;

    @Column(name = "applied_weight", length = 30)
    private String appliedWeight;

    @Column(name = "charged_weight", length = 30)
    private String chargedWeight;

    @Column(name = "billed_weight", length = 30)
    private String billedWeight;

    @Column(nullable = false, length = 50)
    private String action;

    @Column(length = 30)
    private String charge;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(name = "debit_amount", length = 30)
    private String debitAmount;

    @Column(name = "credit_amount", length = 30)
    private String creditAmount;

    @Column(name = "balance_amount", nullable = false, length = 30)
    private String balanceAmount;

    @Column(name = "balance_weight", nullable = false)
    private double balanceWeight = 0.0;

    @Column(name = "volumetric_weight", length = 30)
    private String volumetricWeight;

    @Column(name = "entered_weight", length = 30)
    private String enteredWeight;

    @Column(name = "can_ship", nullable = false)
    private boolean canShip = true;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
