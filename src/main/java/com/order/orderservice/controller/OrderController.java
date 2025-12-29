package com.order.orderservice.controller;

import com.order.orderservice.dto.OrderRequest;
import com.order.orderservice.dto.TopProductResponse;
import com.order.orderservice.entity.Order;
import com.order.orderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@CrossOrigin("*")
public class OrderController {

    private final OrderService orderService;

    // ✅ CREATE ORDER
    @PostMapping
    public Order create(@RequestBody OrderRequest request){
        return orderService.placeOrder(request);
    }

    // ✅ GET ALL ORDERS
    @GetMapping
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }

    // ✅ TOTAL REVENUE
    @GetMapping("/revenue")
    public double getTotalRevenue() {
        return orderService.getTotalRevenue();
    }

    // 🔥 TOP SELLING PRODUCTS (ONLY ONE ENDPOINT)
    @GetMapping("/top-products")
    public List<TopProductResponse> topProducts() {
        return orderService.getTopProducts();
    }



    // ✅ GET ORDER BY ID
    @GetMapping("/{id}")
    public Order getById(@PathVariable Long id){
        return orderService.getOrder(id);
    }

    // ✅ GET ORDER PRICE
    @GetMapping("/price/{id}")
    public double getOrderPrice(@PathVariable Long id) {
        Order order = orderService.getOrder(id);
        return order.getPrice();
    }

    // ✅ UPDATE STATUS
    @PutMapping("/status/{id}/{status}")
    public Order updateOrderStatus(@PathVariable Long id,
                                   @PathVariable String status){
        return orderService.updateStatus(id, status);
    }
}
