package com.woodmistri.shiprocketmock;

import com.woodmistri.shiprocketmock.clients.GmailSmtpClient;
import com.woodmistri.shiprocketmock.config.SandboxProperties;
import com.woodmistri.shiprocketmock.dtos.common.EmailNotificationDto;
import com.woodmistri.shiprocketmock.facade.EmailNotificationFacade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GmailSmtpClientTest {

    @Mock
    private ObjectProvider<JavaMailSender> mailSenderProvider;

    @Mock
    private JavaMailSender javaMailSender;

    @Mock
    private EmailNotificationFacade emailNotificationFacade;

    private SandboxProperties properties;
    private GmailSmtpClient client;

    @BeforeEach
    void setUp() {
        properties = new SandboxProperties();
        properties.getMail().setEnabled(true);
        properties.getMail().setFrom("from-bot@gmail.com");
        properties.getMail().setTo("to-ops@gmail.com");
        properties.getMail().setSubjectPrefix("[Sandbox]");

        when(emailNotificationFacade.save(any(EmailNotificationDto.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        client = new GmailSmtpClient(mailSenderProvider, properties, emailNotificationFacade);
    }

    @Test
    void sendsEmailViaJavaMailSenderAndLogsSent() {
        when(mailSenderProvider.getIfAvailable()).thenReturn(javaMailSender);

        EmailNotificationDto result = client.sendLifecycleNotification(
                "AWB_ASSIGNED",
                "AWB Assigned 1904001",
                "Order #123 assigned AWB 1904001",
                "1904001");

        ArgumentCaptor<SimpleMailMessage> msgCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(javaMailSender).send(msgCaptor.capture());

        SimpleMailMessage sent = msgCaptor.getValue();
        assertThat(sent.getFrom()).isEqualTo("from-bot@gmail.com");
        assertThat(sent.getTo()).containsExactly("to-ops@gmail.com");
        assertThat(sent.getSubject()).isEqualTo("[Sandbox] AWB Assigned 1904001");
        assertThat(sent.getText()).isEqualTo("Order #123 assigned AWB 1904001");

        assertThat(result.getStatus()).isEqualTo("SENT");
        assertThat(result.getSentAt()).isNotNull();
        assertThat(result.getReferenceId()).isEqualTo("1904001");
    }

    @Test
    void logsSkippedDisabledWhenMailDisabled() {
        properties.getMail().setEnabled(false);

        EmailNotificationDto result = client.sendLifecycleNotification(
                "ORDER_CREATED",
                "Order Created",
                "Body",
                "ORD-1");

        verifyNoInteractions(javaMailSender);
        assertThat(result.getStatus()).isEqualTo("SKIPPED_DISABLED");
    }

    @Test
    void logsFailedWhenSmtpThrowsException() {
        when(mailSenderProvider.getIfAvailable()).thenReturn(javaMailSender);
        doThrow(new MailSendException("SMTP auth error")).when(javaMailSender).send(any(SimpleMailMessage.class));

        EmailNotificationDto result = client.sendLifecycleNotification(
                "ORDER_CREATED",
                "Order Created",
                "Body",
                "ORD-2");

        assertThat(result.getStatus()).isEqualTo("FAILED");
        assertThat(result.getErrorMessage()).contains("SMTP auth error");
    }
}
