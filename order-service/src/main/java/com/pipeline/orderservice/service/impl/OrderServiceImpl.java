package com.pipeline.orderservice.service.impl;

import com.pipeline.orderservice.client.ProductClient;
import com.pipeline.orderservice.dto.OrderRequest;
import com.pipeline.orderservice.dto.OrderResponse;
import com.pipeline.orderservice.dto.ProductDto;
import com.pipeline.orderservice.entity.Order;
import com.pipeline.orderservice.entity.OrderStatus;
import com.pipeline.orderservice.exception.InsufficientStockException;
import com.pipeline.orderservice.exception.ResourceNotFoundException;
import com.pipeline.orderservice.mapper.OrderMapper;
import com.pipeline.orderservice.repository.OrderRepository;
import com.pipeline.orderservice.service.OrderService;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final ProductClient productClient;
    private final Clock clock;

    public OrderServiceImpl(OrderRepository orderRepository, OrderMapper orderMapper,
                            ProductClient productClient, Clock clock) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.productClient = productClient;
        this.clock = clock;
    }

    @Override
    public List<OrderResponse> findAll() {
        return orderRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    /**
     * 1. Récupère le produit auprès du product-service (appel HTTP).
     * 2. Vérifie le stock.
     * 3. Calcule le total côté serveur : on ne fait jamais confiance à un prix envoyé par le client.
     * 4. Enregistre la commande.
     * <p>
     * NOT_SUPPORTED : la méthode s'exécute SANS transaction englobante, pour ne pas garder une connexion
     * base ouverte pendant l'appel réseau (un product-service lent épuiserait le pool de connexions).
     * Seul {@code orderRepository.save()} est transactionnel (Spring Data l'est par défaut).
     */
    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public OrderResponse create(OrderRequest request) {
        ProductDto product = productClient.getProductById(request.productId());
        ensureStockAvailable(product, request.quantity());

        Order order = new Order(product.id(), request.quantity(), product.price(), OrderStatus.CREATED, Instant.now(clock));
        Order saved = orderRepository.save(order);

        log.info("Commande créée : id={}, produit={}, quantité={}, total={}",
                saved.getId(), saved.getProductId(), saved.getQuantity(), saved.getTotalPrice());
        return orderMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new ResourceNotFoundException("Commande", id);
        }
        orderRepository.deleteById(id);
        log.info("Commande supprimée : id={}", id);
    }

    private static void ensureStockAvailable(ProductDto product, int requestedQuantity) {
        if (product.quantity() < requestedQuantity) {
            throw new InsufficientStockException(product.name(), product.quantity(), requestedQuantity);
        }
    }
}
