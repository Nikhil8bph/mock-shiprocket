package com.woodmistri.shiprocketmock.clients;

import com.woodmistri.shiprocketmock.config.SandboxProperties;
import com.woodmistri.shiprocketmock.dtos.common.EmailNotificationDto;
import com.woodmistri.shiprocketmock.facade.EmailNotificationFacade;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class GmailSmtpClient {

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final SandboxProperties sandboxProperties;
    private final EmailNotificationFacade emailNotificationFacade;

    public EmailNotificationDto sendLifecycleNotification(
            String eventType,
            String subjectDetail,
            String bodyText,
            String referenceId) {
        String from = sandboxProperties.getMail().getFrom();
        String to = sandboxProperties.getMail().getTo();
        String prefix = sandboxProperties.getMail().getSubjectPrefix();
        String fullSubject = (prefix != null && !prefix.isBlank() ? prefix + " " : "") + subjectDetail;

        EmailNotificationDto dto = new EmailNotificationDto();
        dto.setEventType(eventType);
        dto.setFromEmail(from);
        dto.setToEmail(to);
        dto.setSubject(fullSubject.length() > 250 ? fullSubject.substring(0, 250) : fullSubject);
        dto.setBodyPreview(bodyText);
        dto.setReferenceId(referenceId);
        dto.setCreatedAt(SandboxUtils.nowIst());

        if (!sandboxProperties.getMail().isEnabled()) {
            dto.setStatus("SKIPPED_DISABLED");
            log.info("[MAIL DISABLED] Event={} Ref={} Subject={} To={}", eventType, referenceId, dto.getSubject(), to);
            return emailNotificationFacade.save(dto);
        }

        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            dto.setStatus("FAILED");
            dto.setErrorMessage("JavaMailSender bean is not configured");
            log.warn("JavaMailSender not available; skipping SMTP dispatch for event={} ref={}", eventType, referenceId);
            return emailNotificationFacade.save(dto);
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(to);
            message.setSubject(dto.getSubject());
            message.setText(bodyText);
            mailSender.send(message);

            dto.setStatus("SENT");
            dto.setSentAt(SandboxUtils.nowIst());
            log.info("Sent Gmail SMTP notification: event={} ref={} from={} to={}", eventType, referenceId, from, to);
        } catch (Exception ex) {
            dto.setStatus("FAILED");
            String msg = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
            dto.setErrorMessage(msg.length() > 490 ? msg.substring(0, 490) : msg);
            log.error("Failed to send Gmail SMTP notification for event={} ref={}: {}", eventType, referenceId, msg);
        }
        return emailNotificationFacade.save(dto);
    }
}
