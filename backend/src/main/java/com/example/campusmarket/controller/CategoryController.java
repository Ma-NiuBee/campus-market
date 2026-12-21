package com.example.campusmarket.controller;

import com.example.campusmarket.common.ApiResponse;
import com.example.campusmarket.entity.Category;
import com.example.campusmarket.repository.CategoryRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryRepository categoryRepository;

    public CategoryController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @GetMapping
    public ApiResponse<List<Category>> list() {
        return ApiResponse.ok(categoryRepository.findAllByOrderBySortOrderAscIdAsc());
    }
}
