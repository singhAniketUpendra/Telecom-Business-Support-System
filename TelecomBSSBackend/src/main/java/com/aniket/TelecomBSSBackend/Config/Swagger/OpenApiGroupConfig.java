package com.aniket.TelecomBSSBackend.Config.Swagger;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiGroupConfig {

    @Bean
    public GroupedOpenApi authGroup() {
        return GroupedOpenApi.builder()
                .group("01-Auth")
                .pathsToMatch("/api/auth/**")
                .build();
    }

    @Bean
    public GroupedOpenApi customerGroup() {
        return GroupedOpenApi.builder()
                .group("02-Customers")
                .pathsToMatch("/api/customers/**")
                .build();
    }

    @Bean
    public GroupedOpenApi planGroup() {
        return GroupedOpenApi.builder()
                .group("03-Plans")
                .pathsToMatch("/api/plans/**")
                .build();
    }

    @Bean
    public GroupedOpenApi subscriptionGroup() {
        return GroupedOpenApi.builder()
                .group("04-Subscriptions")
                .pathsToMatch("/api/subscriptions/**")
                .build();
    }

    @Bean
    public GroupedOpenApi usageGroup() {
        return GroupedOpenApi.builder()
                .group("05-Usage")
                .pathsToMatch("/api/usage/**")
                .build();
    }

    @Bean
    public GroupedOpenApi billingGroup() {
        return GroupedOpenApi.builder()
                .group("06-Billing")
                .pathsToMatch("/api/billing/**")
                .build();
    }
}
