package com.klef.ms.configuration;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {

        // JWT Security Scheme
        SecurityScheme securityScheme =
                new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .in(SecurityScheme.In.HEADER)
                        .name("Authorization");

        // Security requirement
        SecurityRequirement securityRequirement =
                new SecurityRequirement()
                        .addList("bearerAuth");

        return new OpenAPI()

                // Add JWT security scheme
                .components(
                        new Components()
                                .addSecuritySchemes(
                                        "bearerAuth",
                                        securityScheme))

                // Apply security requirement
                .security(
                        List.of(securityRequirement))

                // API information
                .info(
                        new Info()
                                .title(
                                        "DriveEase User Service API")
                                .version("1.0")
                                .description(
                                        "DriveEase User Service REST API Documentation")
                                .contact(
                                        new Contact()
                                                .name("yeswanth")
                                                .email(
                                                        "yeswanth@gmail.com")));
    }
}