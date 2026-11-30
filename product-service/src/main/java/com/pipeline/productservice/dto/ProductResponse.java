package com.pipeline.productservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

/**
 * DTO de sortie : corps JSON renvoyé aux clients (frontend Angular et order-service).
 * Miroir de l'interface TypeScript {@code Product} du frontend.
 */
@Schema(description = "Produit")
public record ProductResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Clavier mécanique") String name,
        @Schema(example = "AZERTY, switches rouges") String description,
        @Schema(example = "89.90") BigDecimal price,
        @Schema(example = "25") Integer quantity) {
}
