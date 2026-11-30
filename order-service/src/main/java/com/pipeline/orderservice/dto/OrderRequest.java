package com.pipeline.orderservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * DTO d'entrée : { "productId": 1, "quantity": 2 }.
 * Miroir de l'interface TypeScript {@code OrderRequest} du frontend.
 * Le prix n'en fait volontairement pas partie : le serveur le récupère auprès du product-service.
 */
@Schema(description = "Commande à passer")
public record OrderRequest(

        @Schema(example = "1")
        @NotNull(message = "Le produit est obligatoire")
        @Positive(message = "Identifiant de produit invalide")
        Long productId,

        @Schema(example = "2")
        @NotNull(message = "La quantité est obligatoire")
        @Min(value = 1, message = "La quantité doit être au moins 1")
        @Max(value = 1000, message = "La quantité est limitée à 1000")
        Integer quantity) {
}
