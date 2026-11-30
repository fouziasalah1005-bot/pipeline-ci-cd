package com.pipeline.orderservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Démarre toute l'application sur un vrai PostgreSQL : configuration, migrations Flyway,
 * cohérence entités/schéma (ddl-auto=validate). Ignoré si Docker n'est pas disponible.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
class OrderServiceApplicationTests {

    @Test
    void contextLoads() {
    }
}
