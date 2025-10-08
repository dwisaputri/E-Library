package com.elibrary.loan.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI loanServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Loan Service API")
                        .description("E-Library Loan Management API Documentation")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("E-Library Team")
                                .email("elibrary@example.com")))
                .servers(List.of(
                        new Server().url("http://localhost:8082").description("Local Server")
                ));
    }
}
