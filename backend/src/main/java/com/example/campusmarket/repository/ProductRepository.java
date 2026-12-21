package com.example.campusmarket.repository;

import com.example.campusmarket.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    List<Product> findBySellerIdOrderByCreatedAtDesc(Long sellerId);

    Page<Product> findByStatus(String status, Pageable pageable);

    Page<Product> findByStatusAndTitleContainingIgnoreCase(String status, String keyword, Pageable pageable);

    List<Product> findByStatus(String status);

    long countByStatus(String status);

    long countByCategoryId(Long categoryId);
}
