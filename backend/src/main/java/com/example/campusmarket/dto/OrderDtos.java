package com.example.campusmarket.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 订单相关的响应对象 */
public final class OrderDtos {

    private OrderDtos() {
    }

    public record CreateOrderRequest(
            @jakarta.validation.constraints.NotNull(message = "商品不能为空") Long productId) {
    }

    public record OrderVO(Long id, String orderNo,
                          Long productId, String productTitle, String productImage,
                          Long buyerId, String buyerName,
                          Long sellerId, String sellerName,
                          BigDecimal price, String status,
                          LocalDateTime createdAt, LocalDateTime updatedAt) {
    }
}
