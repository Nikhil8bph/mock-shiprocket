package com.woodmistri.shiprocketmock.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "sr_ndr_history")
public class NdrHistoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ndr_case_id", nullable = false)
    private NdrCaseEntity ndrCase;

    @Column(name = "ndr_reason", nullable = false, length = 255)
    private String ndrReason;

    @Column(name = "action_by", nullable = false)
    private int actionBy = 3;

    @Column(name = "ndr_attempt", nullable = false)
    private int ndrAttempt = 1;

    @Column(length = 50)
    private String medium;

    @Column(name = "ndr_push_status", nullable = false)
    private int ndrPushStatus = 0;

    @Column(name = "action_taken", length = 50)
    private String actionTaken;

    @Column(length = 500)
    private String comment;

    @Column(name = "proof_recording", length = 500)
    private String proofRecording;

    @Column(name = "proof_image", length = 500)
    private String proofImage;

    @Column(name = "sms_response", nullable = false, length = 100)
    private String smsResponse = "No Response";

    @Column(name = "ndr_raised_at", nullable = false, length = 50)
    private String ndrRaisedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
