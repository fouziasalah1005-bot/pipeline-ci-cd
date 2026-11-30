package com.pipeline.productservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Test d'intégration complet : démarre toute l'application sur un vrai PostgreSQL.
 * Vérifie que la configuration est valide, que les migrations Flyway passent et que
 * les entités JPA correspondent au schéma (ddl-auto=validate).
 * Ignoré (et non en échec) si Docker n'est pas disponible sur la machine.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
class ProductServiceApplicationTests {

    @Test
    void contextLoads() {
    }
}
