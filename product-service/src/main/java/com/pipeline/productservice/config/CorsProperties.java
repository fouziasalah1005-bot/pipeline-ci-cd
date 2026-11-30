package com.pipeline.productservice.config;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Propriétés typées lues depuis application.yml (préfixe {@code app.cors}).
 * {@code @Validated} : l'application refuse de démarrer si la liste est vide.
 *
 * @param allowedOrigins origines autorisées à appeler l'API depuis un navigateur (le frontend)
 */
@Validated
@ConfigurationProperties(prefix = "app.cors")
public record CorsProperties(@NotEmpty List<String> allowedOrigins) {
}
