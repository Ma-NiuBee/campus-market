package com.example.campusmarket.controller;

import com.example.campusmarket.common.ApiResponse;
import com.example.campusmarket.dto.OrderDtos.CreateOrderRequest;
import com.example.campusmarket.dto.OrderDtos.OrderVO;
import com.example.campusmarket.security.AuthContext;
import com.example.campusmarket.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ApiResponse<OrderVO> create(@Valid @RequestBody CreateOrderRequest req, HttpServletRequest request) {
        return ApiResponse.ok("下单成功，等待卖家确认", orderService.create(AuthContext.userId(request), req.productId()));
    }

    @GetMapping("/bought")
    public ApiResponse<List<OrderVO>> bought(HttpServletRequest request) {
        return ApiResponse.ok(orderService.bought(AuthContext.userId(request)));
    }

    @GetMapping("/sold")
    public ApiResponse<List<OrderVO>> sold(HttpServletRequest request) {
        return ApiResponse.ok(orderService.sold(AuthContext.userId(request)));
    }

    @PostMapping("/{id}/confirm")
    public ApiResponse<OrderVO> confirm(@PathVariable Long id, HttpServletRequest request) {
        return ApiResponse.ok("交易已完成", orderService.confirm(AuthContext.userId(request), id));
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<OrderVO> cancel(@PathVariable Long id, HttpServletRequest request) {
        return ApiResponse.ok("订单已取消", orderService.cancel(AuthContext.userId(request), id));
    }
}
