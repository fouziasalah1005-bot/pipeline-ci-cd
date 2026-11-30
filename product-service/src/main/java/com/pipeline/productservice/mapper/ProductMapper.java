package com.pipeline.productservice.mapper;

import com.pipeline.productservice.dto.ProductRequest;
import com.pipeline.productservice.dto.ProductResponse;
import com.pipeline.productservice.entity.Product;
import org.springframework.stereotype.Component;

/**
 * Conversion entre l'entité JPA et les DTO.
 * Centraliser ces conversions évite de les dupliquer dans les services et les controllers.
 */
@Component
public class ProductMapper {

    public Product toEntity(ProductRequest request) {
        return new Product(request.name(), request.description(), request.price(), request.quantity());
    }

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getQuantity());
    }

    /** Applique les valeurs de la requête sur une entité existante (cas du PUT). */
    public void updateEntity(Product product, ProductRequest request) {
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setQuantity(request.quantity());
    }
}
