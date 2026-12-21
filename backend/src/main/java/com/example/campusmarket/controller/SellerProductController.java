package com.example.campusmarket.controller;

import com.example.campusmarket.common.ApiResponse;
import com.example.campusmarket.dto.ProductDtos.ProductRequest;
import com.example.campusmarket.dto.ProductDtos.ProductVO;
import com.example.campusmarket.security.AuthContext;
import com.example.campusmarket.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 卖家商品管理接口（需登录）：发布、编辑、上下架、我的发布。 */
@RestController
@RequestMapping("/api/seller/products")
public class SellerProductController {

    private final ProductService productService;

    public SellerProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ApiResponse<List<ProductVO>> mine(HttpServletRequest request) {
        return ApiResponse.ok(productService.listMine(AuthContext.userId(request)));
    }

    @PostMapping
    public ApiResponse<ProductVO> create(@Valid @RequestBody ProductRequest req, HttpServletRequest request) {
        return ApiResponse.ok("发布成功，等待管理员审核", productService.create(AuthContext.userId(request), req));
    }

    @PutMapping("/{id}")
    public ApiResponse<ProductVO> update(@PathVariable Long id, @Valid @RequestBody ProductRequest req,
                                        HttpServletRequest request) {
        return ApiResponse.ok("修改成功，等待管理员重新审核",
                productService.update(AuthContext.userId(request), id, req));
    }

    @PostMapping("/{id}/offshelf")
    public ApiResponse<ProductVO> offShelf(@PathVariable Long id, HttpServletRequest request) {
        return ApiResponse.ok("商品已下架", productService.offShelf(AuthContext.userId(request), id));
    }

    @PostMapping("/{id}/onshelf")
    public ApiResponse<ProductVO> onShelf(@PathVariable Long id, HttpServletRequest request) {
        return ApiResponse.ok("商品已重新上架", productService.onShelf(AuthContext.userId(request), id));
    }
}
