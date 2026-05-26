package com.menko.rh.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Value("${spring.application.name:menko-rh-service}")
    private String appName;

    @Bean
    public OpenAPI openAPI() {
        SecurityScheme bearerAuth = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("Entrez votre JWT access token");

        return new OpenAPI()
                .info(new Info()
                        .title("Menko RH API")
                        .version("0.1.0")
                        .description("""
                                API REST de la plateforme RH multi-filiales du Groupe Menko.

                                **Authentication:** JWT Bearer Token (access token valide 15 minutes)

                                **Rate Limiting:** 20 req/min sur /auth/login, 100 req/min sur les autres endpoints
                                """)
                        .contact(new Contact()
                                .name("Équipe Menko Digitech")
                                .email("tech@menko-rh.com"))
                        .license(new License().name("Propriétaire")))
                .servers(List.of(
                        new Server().url("/").description("Serveur courant"),
                        new Server().url("http://localhost:8080").description("Développement local")))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", bearerAuth))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
