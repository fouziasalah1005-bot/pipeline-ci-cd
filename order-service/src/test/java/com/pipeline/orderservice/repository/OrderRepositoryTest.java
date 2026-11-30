package com.pipeline.orderservice.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.pipeline.orderservice.TestcontainersConfiguration;
import com.pipeline.orderservice.entity.Order;
import com.pipeline.orderservice.entity.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.testcontainers.junit.jupiter.Testcontainers;

/** Couche repository testée sur un vrai PostgreSQL (schéma créé par Flyway). */
@DataJpaTest
@Import(TestcontainersConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void findAllByOrderByCreatedAtDesc_returnsMostRecentFirst() {
        Order older = new Order(1L, 1, new BigDecimal("10.00"), OrderStatus.CREATED, Instant.parse("2026-01-01T00:00:00Z"));
        Order newer = new Order(2L, 3, new BigDecimal("5.00"), OrderStatus.CREATED, Instant.parse("2026-06-01T00:00:00Z"));
        orderRepository.saveAllAndFlush(List.of(older, newer));

        List<Order> orders = orderRepository.findAllByOrderByCreatedAtDesc();

        assertThat(orders).extracting(Order::getProductId).containsExactly(2L, 1L);
        assertThat(orders.getFirst().getTotalPrice()).isEqualByComparingTo("15.00"); // 5.00 x 3, calculé par l'entité
    }
}
