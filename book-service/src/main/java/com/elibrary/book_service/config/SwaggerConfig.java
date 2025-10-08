package com.elibrary.book_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.servers.Server;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI bookServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Book Service API")
                        .description("E-Library Book Management API Documentation")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("E-Library Team")
                                .email("elibrary@example.com")))
                .servers(List.of(
                        new Server().url("http://localhost:8081").description("Local Server")
                ));
    }
}
