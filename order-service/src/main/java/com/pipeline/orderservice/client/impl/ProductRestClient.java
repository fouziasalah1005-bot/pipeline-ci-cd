package com.pipeline.orderservice.client.impl;

import com.pipeline.orderservice.client.ProductClient;
import com.pipeline.orderservice.dto.ProductDto;
import com.pipeline.orderservice.exception.ProductServiceUnavailableException;
import com.pipeline.orderservice.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Implémentation HTTP de {@link ProductClient} avec le {@link RestClient} de Spring.
 * Traduit les erreurs techniques HTTP en exceptions métier du order-service.
 */
@Component
public class ProductRestClient implements ProductClient {

    private static final Logger log = LoggerFactory.getLogger(ProductRestClient.class);
    private static final String PRODUCT_BY_ID_URI = "/api/products/{id}";

    private final RestClient restClient;

    public ProductRestClient(@Qualifier("productServiceRestClient") RestClient restClient) {
        this.restClient = restClient; // URL de base et timeouts : config/RestClientConfig
    }

    @Override
    public ProductDto getProductById(Long productId) {
        try {
            return restClient.get()
                    .uri(PRODUCT_BY_ID_URI, productId)
                    .retrieve()
                    .onStatus(status -> status.isSameCodeAs(HttpStatus.NOT_FOUND), (request, response) -> {
                        throw new ResourceNotFoundException("Produit", productId);
                    })
                    .body(ProductDto.class);
        } catch (RestClientException ex) {
            // Service éteint, timeout, ou erreur 5xx du product-service
            log.warn("Appel au product-service en échec pour le produit {} : {}", productId, ex.getMessage());
            throw new ProductServiceUnavailableException("Le product-service ne répond pas", ex);
        }
    }
}
