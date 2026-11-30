package com.pipeline.productservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.pipeline.productservice.dto.ProductResponse;
import com.pipeline.productservice.exception.ResourceNotFoundException;
import com.pipeline.productservice.service.ProductService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Test de la couche HTTP seule (@WebMvcTest charge controllers, @RestControllerAdvice et WebMvcConfigurer).
 * Le service est simulé : on vérifie URL, statuts, JSON, erreurs et CORS — ce que voit le frontend.
 */
@WebMvcTest(ProductController.class)
class ProductControllerTest {

    private static final ProductResponse KEYBOARD =
            new ProductResponse(1L, "Clavier", "AZERTY", new BigDecimal("89.90"), 25);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    @DisplayName("GET /api/products -> 200 + liste JSON")
    void findAll_returnsJsonList() throws Exception {
        when(productService.findAll()).thenReturn(List.of(KEYBOARD));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Clavier"))
                .andExpect(jsonPath("$[0].price").value(89.90));
    }

    @Test
    @DisplayName("POST valide -> 201 + Location")
    void create_valid_returns201WithLocation() throws Exception {
        when(productService.create(any())).thenReturn(KEYBOARD);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Clavier", "description": "AZERTY", "price": 89.90, "quantity": 25}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/products/1"))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("POST invalide -> 400 + détail par champ")
    void create_invalid_returns400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "price": -1, "quantity": 0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Données invalides"))
                .andExpect(jsonPath("$.errors.name").value("Le nom est obligatoire"))
                .andExpect(jsonPath("$.errors.price").value("Le prix doit être positif"));
    }

    @Test
    @DisplayName("GET id inconnu -> 404 + detail")
    void findById_unknown_returns404() throws Exception {
        when(productService.findById(9L)).thenThrow(new ResourceNotFoundException("Produit", 9L));

        mockMvc.perform(get("/api/products/9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Produit introuvable : 9"));
    }

    @Test
    @DisplayName("GET id non numérique -> 400")
    void findById_notANumber_returns400() throws Exception {
        mockMvc.perform(get("/api/products/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Paramètre invalide"));
    }

    @Test
    @DisplayName("CORS : le preflight du frontend Angular est accepté")
    void cors_allowsAngularFrontend() throws Exception {
        mockMvc.perform(options("/api/products")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
    }

    @Test
    @DisplayName("CORS : une origine inconnue est refusée")
    void cors_rejectsUnknownOrigin() throws Exception {
        mockMvc.perform(options("/api/products")
                        .header("Origin", "http://evil.example")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }
}
