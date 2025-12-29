package com.order.orderservice.service;

import com.order.orderservice.dto.OrderRequest;
import com.order.orderservice.dto.ProductResponse;
import com.order.orderservice.dto.StockUpdateRequest;
import com.order.orderservice.dto.TopProductResponse;
import com.order.orderservice.entity.Order;
import com.order.orderservice.entity.OrderStatus;
import com.order.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.order.orderservice.entity.OrderStatus;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;

    @Value("${inventory.service.url}")
    private String inventoryUrl;

    public Order placeOrder(OrderRequest request) {

        System.out.println("----Order Service Started----");
        System.out.println("Product Id = " + request.getProductId());
        System.out.println("Qty = " + request.getQuantity());

        // 1️⃣ Get product from Inventory
        ProductResponse product = restTemplate.getForObject(
                inventoryUrl + "/" + request.getProductId(),
                ProductResponse.class
        );

        if (product == null) {
            throw new RuntimeException("Product Not Found");
        }

        if (product.getQuantity() < request.getQuantity()) {
            throw new RuntimeException("Not enough stock");
        }

        // 2️⃣ Prepare stock update request
        StockUpdateRequest stockRequest = new StockUpdateRequest();
        stockRequest.setQuantity(request.getQuantity());

        // 3️⃣ Update inventory stock (CORRECT CALL)
        restTemplate.put(
                inventoryUrl + "/" + request.getProductId(),
                stockRequest
        );

        // 4️⃣ Save order
        Order order = new Order();
        order.setProductId(request.getProductId());
        order.setQuantity(request.getQuantity());
        order.setPrice(product.getPrice() * request.getQuantity());
        order.setStatus(OrderStatus.PLACED);

        return orderRepository.save(order);
    }

    public Order getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order Not Found"));
    }

    public Order updateStatus(Long id, String status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order Not Found"));

        order.setStatus(OrderStatus.valueOf(status));
        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public double getTotalRevenue() {
        return orderRepository.findAll()
                .stream()
                .mapToDouble(Order::getPrice)
                .sum();
    }

    public List<TopProductResponse> getTopProducts() {
        return orderRepository.findTopSellingProducts();
    }
}

