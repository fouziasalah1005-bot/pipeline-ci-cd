package com.pipeline.productservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pipeline.productservice.dto.ProductRequest;
import com.pipeline.productservice.dto.ProductResponse;
import com.pipeline.productservice.entity.Product;
import com.pipeline.productservice.exception.ResourceNotFoundException;
import com.pipeline.productservice.mapper.ProductMapper;
import com.pipeline.productservice.repository.ProductRepository;
import com.pipeline.productservice.service.impl.ProductServiceImpl;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Test unitaire de la couche service : pas de Spring, pas de base, repository simulé. */
@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    private ProductServiceImpl productService;

    @BeforeEach
    void setUp() {
        productService = new ProductServiceImpl(productRepository, new ProductMapper()); // vrai mapper
    }

    @Test
    @DisplayName("create : enregistre l'entité et renvoie le DTO")
    void create_savesAndReturnsResponse() {
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse response = productService.create(
                new ProductRequest("Stylo", "Bleu", new BigDecimal("2.50"), 10));

        assertThat(response.name()).isEqualTo("Stylo");
        assertThat(response.price()).isEqualByComparingTo("2.50");
        assertThat(response.quantity()).isEqualTo(10);
    }

    @Test
    @DisplayName("update : modifie l'entité existante")
    void update_modifiesExistingEntity() {
        Product existing = new Product("Ancien", "", new BigDecimal("1.00"), 1);
        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));

        ProductResponse response = productService.update(1L,
                new ProductRequest("Nouveau", "desc", new BigDecimal("3.00"), 7));

        assertThat(response.name()).isEqualTo("Nouveau");
        assertThat(existing.getQuantity()).isEqualTo(7);
    }

    @Test
    @DisplayName("findById : id inconnu -> ResourceNotFoundException")
    void findById_unknownId_throwsNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Produit introuvable : 99");
    }

    @Test
    @DisplayName("delete : id inconnu -> rien n'est supprimé")
    void delete_unknownId_deletesNothing() {
        when(productRepository.existsById(5L)).thenReturn(false);

        assertThatThrownBy(() -> productService.delete(5L)).isInstanceOf(ResourceNotFoundException.class);
        verify(productRepository, never()).deleteById(any());
    }
}
