package com.sports.management.athlete.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Athlete Service API",
                version = "v1",
                description = "RESTful API quản lý vận động viên trong Sports Management System"
        )
)
public class OpenApiConfig {
}
