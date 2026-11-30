package com.pipeline.orderservice.config;

import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Propriétés {@code app.product-service.*} : comment joindre le product-service.
 * L'application refuse de démarrer si l'URL est absente.
 *
 * @param url            URL de base, ex. http://localhost:8081 (http://product-service:8081 en Docker)
 * @param connectTimeout délai max pour établir la connexion
 * @param readTimeout    délai max pour recevoir la réponse
 */
@Validated
@ConfigurationProperties(prefix = "app.product-service")
public record ProductServiceProperties(
        @NotNull URI url,
        @DefaultValue("2s") Duration connectTimeout,
        @DefaultValue("5s") Duration readTimeout) {
}
