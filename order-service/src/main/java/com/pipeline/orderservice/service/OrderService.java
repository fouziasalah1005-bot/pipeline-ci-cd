package com.pipeline.orderservice.service;

import com.pipeline.orderservice.dto.OrderRequest;
import com.pipeline.orderservice.dto.OrderResponse;
import java.util.List;

/** Contrat de la couche métier « commandes ». */
public interface OrderService {

    /** Commandes de la plus récente à la plus ancienne. */
    List<OrderResponse> findAll();

    /**
     * Passe une commande après vérification du produit et du stock auprès du product-service.
     *
     * @throws com.pipeline.orderservice.exception.ResourceNotFoundException          produit inexistant
     * @throws com.pipeline.orderservice.exception.InsufficientStockException         stock insuffisant
     * @throws com.pipeline.orderservice.exception.ProductServiceUnavailableException product-service injoignable
     */
    OrderResponse create(OrderRequest request);

    /** @throws com.pipeline.orderservice.exception.ResourceNotFoundException commande inexistante */
    void delete(Long id);
}
