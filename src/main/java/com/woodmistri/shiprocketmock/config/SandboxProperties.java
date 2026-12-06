package com.woodmistri.shiprocketmock.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "sandbox")
public class SandboxProperties {

    @NotBlank(message = "sandbox.base-url must not be blank")
    private String baseUrl = "http://localhost:8080";

    @Valid
    private Mail mail = new Mail();

    @Valid
    private Auth auth = new Auth();

    @Getter
    @Setter
    public static class Mail {
        private boolean enabled = true;

        @NotBlank(message = "Mandatory environment variable MAIL_FROM (sandbox.mail.from) must be provided")
        @Email(message = "MAIL_FROM must be a valid email address")
        private String from;

        @NotBlank(message = "Mandatory environment variable MAIL_TO (sandbox.mail.to) must be provided")
        @Email(message = "MAIL_TO must be a valid email address")
        private String to;

        private String subjectPrefix = "[Shiprocket Sandbox]";
    }

    @Getter
    @Setter
    public static class Auth {
        @Min(1)
        private long tokenTtlHours = 240L;

        @NotBlank
        private String defaultUserEmail = "sandbox@shiprocket.local";

        @NotBlank(message = "Mandatory environment variable SANDBOX_API_PASSWORD (sandbox.auth.default-user-password) must be provided")
        private String defaultUserPassword;

        private Long defaultCompanyId = 25149L;

        private String defaultCompanyName = "Woodmistri Sandbox";
    }
}
