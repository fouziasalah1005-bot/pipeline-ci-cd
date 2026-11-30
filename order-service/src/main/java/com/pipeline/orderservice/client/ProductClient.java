package com.pipeline.orderservice.client;

import com.pipeline.orderservice.dto.ProductDto;

/**
 * Port de sortie vers le product-service.
 * La couche service dépend de cette interface : elle ignore si l'appel se fait en HTTP, via Feign,
 * ou par messagerie. On peut la simuler facilement dans les tests.
 */
public interface ProductClient {

    /**
     * @throws com.pipeline.orderservice.exception.ResourceNotFoundException          si le produit n'existe pas
     * @throws com.pipeline.orderservice.exception.ProductServiceUnavailableException si le service ne répond pas
     */
    ProductDto getProductById(Long productId);
}
