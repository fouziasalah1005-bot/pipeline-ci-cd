package com.pipeline.productservice.repository;

import com.pipeline.productservice.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Couche d'accès aux données. Spring Data JPA génère l'implémentation au démarrage
 * (findAll, findById, save, deleteById, existsById...).
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
}
