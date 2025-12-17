package com.example.helpdesk.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Helpdesk System API")
                        .version("1.0.0")
                        .description("""
                                REST API для системы поддержки клиентов (Helpdesk System).
                                
                                ## Основные возможности:
                                - Управление тикетами (создание, обновление, изменение статуса)
                                - Управление пользователями (клиенты, агенты, администраторы)
                                - Комментарии к тикетам (публичные и внутренние)
                                - База знаний (статьи)
                                - Категории тикетов и статей
                                - Отчеты и статистика
                                
                                """)
                        .contact(new Contact()
                                .name("Helpdesk")
                                .email("helpdesk@example.com"))
                        .license(new License()
                                .name("Internal Use Only")
                                .url("")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local development server"),
                        new Server().url("http://localhost:8080/api-docs").description("API base path")
                ));
    }
}

