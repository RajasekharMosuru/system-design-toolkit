package com.rajasekhar.systemdesigntoolkit.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("System Design Toolkit API")
                        .description("Production-grade distributed systems patterns: Rate Limiter, Circuit Breaker, Idempotency, Retry, Distributed Lock, Saga")
                        .version("1.0.0"));
    }
}
