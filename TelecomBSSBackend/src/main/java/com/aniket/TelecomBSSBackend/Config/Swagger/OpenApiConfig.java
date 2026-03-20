package com.aniket.TelecomBSSBackend.Config.Swagger;

import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.*;
import io.swagger.v3.oas.models.security.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI telecomBssOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Telecom BSS Backend System API")
                        .description("""
                                A telecom-grade BSS backend built with Spring Boot.
                                
                                Modules:
                                - Customer Management
                                - Plan Management
                                - Subscription Lifecycle (ACTIVE/EXPIRED)
                                - Usage Tracking
                                - Billing + Monthly Scheduler
                                - PDF Bill Download
                                - Email Notification
                                
                                Security:
                                - JWT Authentication + Role-based Authorization
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Aniket Singh")
                                .email("singhaniketupendra821@gmail.com"))
                )
                // JWT Bearer config for Swagger "Authorize" button
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme()
                                .name("bearerAuth")
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                ));
    }
}

// http://localhost:8081/swagger-ui/index.html