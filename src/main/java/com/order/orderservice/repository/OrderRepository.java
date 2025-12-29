package com.order.orderservice.repository;

import com.order.orderservice.dto.TopProductResponse;
import com.order.orderservice.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("""
        SELECT new com.order.orderservice.dto.TopProductResponse(
            o.productId,
            SUM(o.quantity),
            SUM(o.price)
        )
        FROM Order o
        WHERE o.status = 'SUCCESS'
        GROUP BY o.productId
        ORDER BY SUM(o.quantity) DESC
    """)
    List<TopProductResponse> findTopSellingProducts();
}
