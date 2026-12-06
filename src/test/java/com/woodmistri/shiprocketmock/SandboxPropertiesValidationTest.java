package com.woodmistri.shiprocketmock;

import com.woodmistri.shiprocketmock.config.SandboxProperties;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class SandboxPropertiesValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void missingMailFromAndMailToFailsValidation() {
        SandboxProperties props = new SandboxProperties();
        props.getMail().setFrom("");
        props.getMail().setTo(null);
        props.getAuth().setDefaultUserPassword("test-pass");

        Set<ConstraintViolation<SandboxProperties>> violations = validator.validate(props);
        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .contains("mail.from", "mail.to");
    }

    @Test
    void missingDefaultUserPasswordFailsValidation() {
        SandboxProperties props = new SandboxProperties();
        props.getMail().setFrom("sender@example.com");
        props.getMail().setTo("receiver@example.com");
        props.getAuth().setDefaultUserPassword("");

        Set<ConstraintViolation<SandboxProperties>> violations = validator.validate(props);
        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .contains("auth.defaultUserPassword");
    }

    @Test
    void invalidEmailFormatFailsValidation() {
        SandboxProperties props = new SandboxProperties();
        props.getMail().setFrom("not-an-email");
        props.getMail().setTo("receiver@example.com");
        props.getAuth().setDefaultUserPassword("test-pass");

        Set<ConstraintViolation<SandboxProperties>> violations = validator.validate(props);
        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .contains("mail.from");
    }

    @Test
    void validMandatoryMailPropertiesPassValidation() {
        SandboxProperties props = new SandboxProperties();
        props.getMail().setFrom("sender@example.com");
        props.getMail().setTo("receiver@example.com");
        props.getAuth().setDefaultUserPassword("test-pass");

        Set<ConstraintViolation<SandboxProperties>> violations = validator.validate(props);
        assertThat(violations).isEmpty();
    }
}
