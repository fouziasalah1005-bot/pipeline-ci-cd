package com.pipeline.productservice.service;

import com.pipeline.productservice.dto.ProductRequest;
import com.pipeline.productservice.dto.ProductResponse;
import java.util.List;

/**
 * Contrat de la couche métier « produits ».
 * Le controller dépend de cette interface, pas de son implémentation.
 */
public interface ProductService {

    List<ProductResponse> findAll();

    /** @throws com.pipeline.productservice.exception.ResourceNotFoundException si l'id n'existe pas */
    ProductResponse findById(Long id);

    ProductResponse create(ProductRequest request);

    /** @throws com.pipeline.productservice.exception.ResourceNotFoundException si l'id n'existe pas */
    ProductResponse update(Long id, ProductRequest request);

    /** @throws com.pipeline.productservice.exception.ResourceNotFoundException si l'id n'existe pas */
    void delete(Long id);
}
