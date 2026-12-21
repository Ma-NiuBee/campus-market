package com.example.campusmarket.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 商品相关的请求 / 响应对象 */
public final class ProductDtos {

    private ProductDtos() {
    }

    public record ProductRequest(
            @NotBlank(message = "商品标题不能为空")
            @Size(max = 100, message = "标题不能超过 100 个字符")
            String title,
            @NotBlank(message = "商品描述不能为空")
            @Size(max = 2000, message = "描述不能超过 2000 个字符")
            String description,
            @NotNull(message = "价格不能为空")
            @DecimalMin(value = "0.01", message = "价格必须大于 0")
            @Digits(integer = 8, fraction = 2, message = "价格最多保留两位小数")
            BigDecimal price,
            @NotNull(message = "请选择商品分类")
            Long categoryId,
            @Size(max = 255, message = "图片地址过长")
            String coverImage) {
    }

    public record RejectRequest(
            @NotBlank(message = "请填写驳回原因")
            @Size(max = 200, message = "驳回原因不能超过 200 个字符")
            String reason) {
    }

    public record ProductVO(Long id, String title, String description, BigDecimal price,
                            Long categoryId, String categoryName,
                            Long sellerId, String sellerName,
                            String coverImage, String status, String rejectReason,
                            LocalDateTime createdAt, LocalDateTime updatedAt) {
    }
}
