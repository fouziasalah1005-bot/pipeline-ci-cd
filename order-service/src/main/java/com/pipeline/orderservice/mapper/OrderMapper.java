package com.pipeline.orderservice.mapper;

import com.pipeline.orderservice.dto.OrderResponse;
import com.pipeline.orderservice.entity.Order;
import org.springframework.stereotype.Component;

/** Conversion entité -> DTO. La création de l'entité reste dans le service (elle dépend du produit distant). */
@Component
public class OrderMapper {

    public OrderResponse toResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getProductId(),
                order.getQuantity(),
                order.getUnitPrice(),
                order.getTotalPrice(),
                order.getStatus(),
                order.getCreatedAt());
    }
}
