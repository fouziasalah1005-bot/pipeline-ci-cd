package com.pipeline.orderservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.pipeline.orderservice.dto.OrderResponse;
import com.pipeline.orderservice.entity.OrderStatus;
import com.pipeline.orderservice.exception.InsufficientStockException;
import com.pipeline.orderservice.exception.ProductServiceUnavailableException;
import com.pipeline.orderservice.service.OrderService;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    private static final String VALID_BODY = """
            {"productId": 1, "quantity": 2}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Test
    @DisplayName("POST valide -> 201 + Location + JSON")
    void create_returns201() throws Exception {
        when(orderService.create(any())).thenReturn(new OrderResponse(7L, 1L, 2, new BigDecimal("89.90"),
                new BigDecimal("179.80"), OrderStatus.CREATED, Instant.parse("2026-11-30T10:00:00Z")));

        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/orders/7"))
                .andExpect(jsonPath("$.totalPrice").value(179.80))
                .andExpect(jsonPath("$.status").value("CREATED"))
                .andExpect(jsonPath("$.createdAt").value("2026-11-30T10:00:00Z"));
    }

    @Test
    @DisplayName("Stock insuffisant -> 409 + detail")
    void create_insufficientStock_returns409() throws Exception {
        when(orderService.create(any())).thenThrow(new InsufficientStockException("Écran", 8, 50));

        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Stock insuffisant pour « Écran » : 8 disponible(s), 50 demandé(s)"));
    }

    @Test
    @DisplayName("product-service indisponible -> 503")
    void create_productServiceDown_returns503() throws Exception {
        when(orderService.create(any()))
                .thenThrow(new ProductServiceUnavailableException("Le product-service ne répond pas", null));

        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.title").value("Service indisponible"));
    }

    @Test
    @DisplayName("Quantité 0 -> 400 + erreur sur le champ")
    void create_zeroQuantity_returns400() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"productId": 1, "quantity": 0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.quantity").value("La quantité doit être au moins 1"));
    }

    @Test
    @DisplayName("JSON illisible -> 400 (géré par ResponseEntityExceptionHandler)")
    void create_malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content("{pas du json"))
                .andExpect(status().isBadRequest());
    }
}
