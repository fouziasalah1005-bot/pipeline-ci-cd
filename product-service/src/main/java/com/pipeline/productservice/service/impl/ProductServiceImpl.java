package com.pipeline.productservice.service.impl;

import com.pipeline.productservice.dto.ProductRequest;
import com.pipeline.productservice.dto.ProductResponse;
import com.pipeline.productservice.entity.Product;
import com.pipeline.productservice.exception.ResourceNotFoundException;
import com.pipeline.productservice.mapper.ProductMapper;
import com.pipeline.productservice.repository.ProductRepository;
import com.pipeline.productservice.service.ProductService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true) // lecture seule par défaut ; les méthodes d'écriture le redéfinissent
public class ProductServiceImpl implements ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);
    private static final String RESOURCE_NAME = "Produit";

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    // Injection par constructeur : dépendances explicites, final, et faciles à remplacer en test.
    public ProductServiceImpl(ProductRepository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    @Override
    public List<ProductResponse> findAll() {
        return productRepository.findAll().stream()
                .map(productMapper::toResponse)
                .toList();
    }

    @Override
    public ProductResponse findById(Long id) {
        return productMapper.toResponse(getProductOrThrow(id));
    }

    @Override
    @Transactional
    public ProductResponse create(ProductRequest request) {
        Product saved = productRepository.save(productMapper.toEntity(request));
        log.info("Produit créé : id={}, nom={}", saved.getId(), saved.getName());
        return productMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = getProductOrThrow(id);
        productMapper.updateEntity(product, request);
        // Pas de save() : l'entité est "managed", JPA écrit les changements au commit (dirty checking).
        log.info("Produit modifié : id={}", id);
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException(RESOURCE_NAME, id);
        }
        productRepository.deleteById(id);
        log.info("Produit supprimé : id={}", id);
    }

    private Product getProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, id));
    }
}
