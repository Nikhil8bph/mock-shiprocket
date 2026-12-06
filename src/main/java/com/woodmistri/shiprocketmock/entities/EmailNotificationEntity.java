package com.woodmistri.shiprocketmock.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "sr_email_notifications")
public class EmailNotificationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_type", nullable = false, length = 80)
    private String eventType;

    @Column(name = "from_email", nullable = false, length = 191)
    private String fromEmail;

    @Column(name = "to_email", nullable = false, length = 191)
    private String toEmail;

    @Column(nullable = false, length = 255)
    private String subject;

    @Column(name = "body_preview", nullable = false, columnDefinition = "TEXT")
    private String bodyPreview;

    @Column(name = "reference_id", length = 100)
    private String referenceId;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(name = "error_message", length = 500)
    private String errorMessage;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
