package com.pipeline.orderservice.dto;

import java.math.BigDecimal;

/**
 * Vue locale d'un produit, lue dans la réponse du product-service (GET /api/products/{id}).
 * <p>
 * Copie volontaire et partielle du {@code ProductResponse} du product-service : des microservices
 * ne partagent pas de code, seulement un contrat JSON. Les champs inconnus (description) sont ignorés.
 */
public record ProductDto(Long id, String name, BigDecimal price, Integer quantity) {
}
