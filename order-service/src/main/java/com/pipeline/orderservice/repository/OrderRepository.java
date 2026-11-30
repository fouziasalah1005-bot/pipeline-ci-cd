package com.pipeline.orderservice.repository;

import com.pipeline.orderservice.entity.Order;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /** Requête dérivée du nom : SELECT ... FROM orders ORDER BY created_at DESC. */
    List<Order> findAllByOrderByCreatedAtDesc();
}
