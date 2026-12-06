package com.payment.platform.account.service.infrastructure.configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Account Service API",
                version = "v1",
                description = "REST API to open, query and manage bank account lifecycle.",
                contact = @Contact(name = "Payment Platform"),
                license = @License(name = "Internal API")
        )
)
public class OpenApiConfiguration {
}
