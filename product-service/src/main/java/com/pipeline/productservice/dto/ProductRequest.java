package com.pipeline.productservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * DTO d'entrée : corps JSON reçu en création (POST) et en modification (PUT).
 * Miroir de l'interface TypeScript {@code ProductRequest} du frontend.
 */
@Schema(description = "Données d'un produit à créer ou modifier")
public record ProductRequest(

        @Schema(example = "Clavier mécanique")
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100, message = "Le nom fait au maximum 100 caractères")
        String name,

        @Schema(example = "AZERTY, switches rouges")
        @Size(max = 500, message = "La description fait au maximum 500 caractères")
        String description,

        @Schema(example = "89.90")
        @NotNull(message = "Le prix est obligatoire")
        @DecimalMin(value = "0.0", message = "Le prix doit être positif")
        @Digits(integer = 8, fraction = 2, message = "Le prix a au maximum 2 décimales")
        BigDecimal price,

        @Schema(example = "25")
        @NotNull(message = "Le stock est obligatoire")
        @Min(value = 0, message = "Le stock doit être positif")
        Integer quantity) {
}
