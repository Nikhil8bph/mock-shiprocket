package com.woodmistri.shiprocketmock.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    public static final String BEARER_AUTH_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI shiprocketSandboxOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Shiprocket Sandbox Mock API")
                        .version("v1")
                        .description("Stateful local and Render-ready Shiprocket API v1 sandbox replicating all 16 Shiprocket API categories, Bearer token authentication, MySQL persistence, and Gmail SMTP lifecycle notifications.")
                        .contact(new Contact().name("Woodmistri Sandbox")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH_SCHEME))
                .components(new Components()
                        .addSecuritySchemes(BEARER_AUTH_SCHEME, new SecurityScheme()
                                .name(BEARER_AUTH_SCHEME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("Token")
                                .description("Obtain a token from POST /v1/external/auth/login")));
    }
}
