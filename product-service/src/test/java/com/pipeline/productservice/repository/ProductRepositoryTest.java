package com.pipeline.productservice.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.pipeline.productservice.TestcontainersConfiguration;
import com.pipeline.productservice.entity.Product;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Couche repository testée sur un vrai PostgreSQL, avec le schéma créé par les migrations Flyway.
 */
@DataJpaTest
@Import(TestcontainersConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @Test
    void flywayMigrations_insertDemoProducts() {
        assertThat(productRepository.findAll())
                .extracting(Product::getName)
                .contains("Clavier mécanique", "Souris sans fil", "Écran 27 pouces");
    }

    @Test
    void save_setsIdAuditAndVersion() {
        Product saved = productRepository.saveAndFlush(new Product("Stylo", "Bleu", new BigDecimal("2.50"), 10));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getVersion()).isZero();
    }

    @Test
    void checkConstraint_rejectsNegativePrice() {
        // Même si la validation Java était contournée, la base refuse un prix négatif (contrainte SQL).
        Product invalid = new Product("Invalide", null, new BigDecimal("-1.00"), 1);

        assertThatThrownBy(() -> productRepository.saveAndFlush(invalid))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
