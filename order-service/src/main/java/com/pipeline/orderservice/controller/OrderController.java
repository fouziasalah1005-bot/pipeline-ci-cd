package com.pipeline.orderservice.controller;

import com.pipeline.orderservice.dto.OrderRequest;
import com.pipeline.orderservice.dto.OrderResponse;
import com.pipeline.orderservice.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Couche HTTP de l'API commandes.
 * Chaque méthode correspond à une méthode de {@code frontend/src/app/services/order.service.ts}.
 */
@RestController
@RequestMapping(OrderController.BASE_PATH)
@Tag(name = "Commandes", description = "Passage et suivi des commandes")
public class OrderController {

    public static final String BASE_PATH = "/api/orders";

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    @Operation(summary = "Lister les commandes (plus récentes d'abord)")
    public List<OrderResponse> findAll() {
        return orderService.findAll();
    }

    @PostMapping
    @Operation(summary = "Passer une commande", description = "Vérifie le produit et le stock auprès du product-service")
    @ApiResponse(responseCode = "201", description = "Commande créée")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Produit introuvable")
    @ApiResponse(responseCode = "409", description = "Stock insuffisant")
    @ApiResponse(responseCode = "503", description = "product-service indisponible")
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody OrderRequest request) {
        OrderResponse created = orderService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une commande")
    @ApiResponse(responseCode = "204", description = "Commande supprimée")
    @ApiResponse(responseCode = "404", description = "Commande introuvable")
    public void delete(@PathVariable Long id) {
        orderService.delete(id);
    }
}
