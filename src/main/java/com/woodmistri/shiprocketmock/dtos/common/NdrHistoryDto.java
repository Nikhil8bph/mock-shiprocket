package com.woodmistri.shiprocketmock.dtos.common;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NdrHistoryDto {
    private Long id;
    private Long ndrCaseId;
    private String ndrReason;
    private int actionBy = 3;
    private int ndrAttempt = 1;
    private String medium;
    private int ndrPushStatus;
    private String actionTaken;
    private String comment;
    private String proofRecording;
    private String proofImage;
    private String smsResponse = "No Response";
    private String ndrRaisedAt;
    private LocalDateTime createdAt;
}
