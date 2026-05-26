package com.jira.taskmanager.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Enterprise Jira-Like Task Management System API")
                        .version("1.0.0")
                        .description("A high-fidelity Spring Boot 3 enterprise REST backend for collaborative task and project management, complete with tracking, commenting, progress analytics, and change-auditing.")
                        .contact(new Contact()
                                .name("Enterprise Software Engineering Group")
                                .email("eng-group@enterprise.com")));
    }
}
