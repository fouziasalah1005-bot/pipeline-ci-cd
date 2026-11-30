package com.pipeline.productservice;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Démarre un vrai PostgreSQL (même image que docker-compose.yml) dans Docker pour les tests d'intégration.
 * {@code @ServiceConnection} branche automatiquement la datasource Spring sur ce conteneur :
 * pas d'URL, de port ni de mot de passe à configurer.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    public static final String POSTGRES_IMAGE = "postgres:17-alpine";

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgresContainer() {
        return new PostgreSQLContainer(POSTGRES_IMAGE);
    }
}
