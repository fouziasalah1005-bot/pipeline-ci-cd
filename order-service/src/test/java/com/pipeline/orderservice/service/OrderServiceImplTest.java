package com.pipeline.orderservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pipeline.orderservice.client.ProductClient;
import com.pipeline.orderservice.dto.OrderRequest;
import com.pipeline.orderservice.dto.OrderResponse;
import com.pipeline.orderservice.dto.ProductDto;
import com.pipeline.orderservice.entity.Order;
import com.pipeline.orderservice.entity.OrderStatus;
import com.pipeline.orderservice.exception.InsufficientStockException;
import com.pipeline.orderservice.exception.ProductServiceUnavailableException;
import com.pipeline.orderservice.exception.ResourceNotFoundException;
import com.pipeline.orderservice.mapper.OrderMapper;
import com.pipeline.orderservice.repository.OrderRepository;
import com.pipeline.orderservice.service.impl.OrderServiceImpl;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Logique métier testée sans Spring : le product-service (ProductClient) et la base sont simulés. */
@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    private static final Instant NOW = Instant.parse("2026-11-30T10:00:00Z");
    private static final ProductDto KEYBOARD = new ProductDto(1L, "Clavier", new BigDecimal("89.90"), 25);

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductClient productClient;

    private OrderServiceImpl orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderServiceImpl(orderRepository, new OrderMapper(), productClient,
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    @DisplayName("create : total calculé avec le prix du product-service")
    void create_computesTotalFromRemotePrice() {
        when(productClient.getProductById(1L)).thenReturn(KEYBOARD);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.create(new OrderRequest(1L, 2));

        assertThat(response.unitPrice()).isEqualByComparingTo("89.90");
        assertThat(response.totalPrice()).isEqualByComparingTo("179.80");
        assertThat(response.status()).isEqualTo(OrderStatus.CREATED);
        assertThat(response.createdAt()).isEqualTo(NOW);
    }

    @Test
    @DisplayName("create : stock insuffisant -> refus, rien n'est enregistré")
    void create_insufficientStock_throwsAndSavesNothing() {
        when(productClient.getProductById(1L)).thenReturn(KEYBOARD);

        assertThatThrownBy(() -> orderService.create(new OrderRequest(1L, 26)))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessage("Stock insuffisant pour « Clavier » : 25 disponible(s), 26 demandé(s)");
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("create : product-service indisponible -> l'exception remonte, rien n'est enregistré")
    void create_productServiceDown_propagates() {
        when(productClient.getProductById(1L))
                .thenThrow(new ProductServiceUnavailableException("Le product-service ne répond pas", null));

        assertThatThrownBy(() -> orderService.create(new OrderRequest(1L, 1)))
                .isInstanceOf(ProductServiceUnavailableException.class);
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("delete : id inconnu -> ResourceNotFoundException")
    void delete_unknownId_throwsNotFound() {
        when(orderRepository.existsById(42L)).thenReturn(false);

        assertThatThrownBy(() -> orderService.delete(42L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Commande introuvable : 42");
    }
}
