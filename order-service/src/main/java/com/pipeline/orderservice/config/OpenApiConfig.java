package com.pipeline.orderservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Swagger UI : http://localhost:8082/swagger-ui.html — JSON : http://localhost:8082/v3/api-docs */
@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI orderServiceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Order Service API")
                .description("Commandes : consommé par le frontend Angular, appelle le product-service")
                .version("v1"));
    }
}
