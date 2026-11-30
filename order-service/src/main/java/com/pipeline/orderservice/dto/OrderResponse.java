package com.pipeline.orderservice.dto;

import com.pipeline.orderservice.entity.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;

/** DTO de sortie. Miroir de l'interface TypeScript {@code Order} du frontend. */
@Schema(description = "Commande")
public record OrderResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "1") Long productId,
        @Schema(example = "2") Integer quantity,
        @Schema(example = "89.90") BigDecimal unitPrice,
        @Schema(example = "179.80") BigDecimal totalPrice,
        @Schema(example = "CREATED") OrderStatus status,
        @Schema(example = "2026-11-30T14:35:37Z") Instant createdAt) {
}
