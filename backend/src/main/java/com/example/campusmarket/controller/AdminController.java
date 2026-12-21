package com.example.campusmarket.controller;

import com.example.campusmarket.common.ApiResponse;
import com.example.campusmarket.common.PageResult;
import com.example.campusmarket.dto.AuthDtos.UserVO;
import com.example.campusmarket.dto.ProductDtos.ProductVO;
import com.example.campusmarket.dto.ProductDtos.RejectRequest;
import com.example.campusmarket.dto.StatsDtos.StatsVO;
import com.example.campusmarket.service.AdminService;
import com.example.campusmarket.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

/** 管理员接口：商品审核、用户管理、数据统计、CSV 导出。由拦截器统一校验 ADMIN 角色。 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final ProductService productService;

    public AdminController(AdminService adminService, ProductService productService) {
        this.adminService = adminService;
        this.productService = productService;
    }

    @GetMapping("/products")
    public ApiResponse<PageResult<ProductVO>> products(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(productService.adminList(status, keyword, page, size));
    }

    @PostMapping("/products/{id}/approve")
    public ApiResponse<ProductVO> approve(@PathVariable Long id) {
        return ApiResponse.ok("审核通过，商品已上架", productService.approve(id));
    }

    @PostMapping("/products/{id}/reject")
    public ApiResponse<ProductVO> reject(@PathVariable Long id, @Valid @RequestBody RejectRequest req) {
        return ApiResponse.ok("已驳回该商品", productService.reject(id, req.reason().trim()));
    }

    @GetMapping("/users")
    public ApiResponse<PageResult<UserVO>> users(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(adminService.listUsers(keyword, page, size));
    }

    @PostMapping("/users/{id}/toggle")
    public ApiResponse<UserVO> toggleUser(@PathVariable Long id) {
        UserVO vo = adminService.toggleUser(id);
        return ApiResponse.ok(Boolean.TRUE.equals(vo.enabled()) ? "已启用该账号" : "已禁用该账号", vo);
    }

    @GetMapping("/stats")
    public ApiResponse<StatsVO> stats() {
        return ApiResponse.ok(adminService.stats());
    }

    /** 导出商品 CSV，带 UTF-8 BOM 以便 Excel 正确识别中文 */
    @GetMapping("/products/export")
    public ResponseEntity<byte[]> exportProducts() {
        String csv = productService.exportCsv();
        byte[] bom = new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        byte[] body = csv.getBytes(StandardCharsets.UTF_8);
        byte[] result = new byte[bom.length + body.length];
        System.arraycopy(bom, 0, result, 0, bom.length);
        System.arraycopy(body, 0, result, bom.length, body.length);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"products.csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(result);
    }
}
