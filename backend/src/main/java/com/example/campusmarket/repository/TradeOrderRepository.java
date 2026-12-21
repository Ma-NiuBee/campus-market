package com.example.campusmarket.repository;

import com.example.campusmarket.entity.TradeOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TradeOrderRepository extends JpaRepository<TradeOrder, Long> {

    List<TradeOrder> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);

    List<TradeOrder> findBySellerIdOrderByCreatedAtDesc(Long sellerId);

    List<TradeOrder> findAllByOrderByCreatedAtDesc();

    long countByStatus(String status);
}
