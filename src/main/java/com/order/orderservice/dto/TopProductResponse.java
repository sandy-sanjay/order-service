package com.order.orderservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TopProductResponse {
    private Long productId;
    private Long soldQty;
    private Double revenue;
}
