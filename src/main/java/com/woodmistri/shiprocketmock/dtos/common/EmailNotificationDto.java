package com.woodmistri.shiprocketmock.dtos.common;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EmailNotificationDto {
    private Long id;
    private String eventType;
    private String fromEmail;
    private String toEmail;
    private String subject;
    private String bodyPreview;
    private String referenceId;
    private String status;
    private String errorMessage;
    private LocalDateTime sentAt;
    private LocalDateTime createdAt;
}
