package com.example.campusmarket.service;

import com.example.campusmarket.common.BusinessException;
import com.example.campusmarket.dto.OrderDtos.OrderVO;
import com.example.campusmarket.entity.Product;
import com.example.campusmarket.entity.TradeOrder;
import com.example.campusmarket.entity.User;
import com.example.campusmarket.repository.ProductRepository;
import com.example.campusmarket.repository.TradeOrderRepository;
import com.example.campusmarket.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OrderService {

    private final TradeOrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderService(TradeOrderRepository orderRepository, ProductRepository productRepository,
                        UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    /** 买家下单：商品 ON_SALE -> LOCKED，订单 PENDING（待卖家确认） */
    @Transactional
    public OrderVO create(Long userId, Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException(404, "商品不存在"));
        if (!Product.ON_SALE.equals(product.getStatus())) {
            throw new BusinessException(409, "该商品当前不可购买（可能已下架或已被预订）");
        }
        if (product.getSellerId().equals(userId)) {
            throw new BusinessException(400, "不能购买自己发布的商品");
        }
        TradeOrder order = new TradeOrder();
        order.setOrderNo(generateOrderNo());
        order.setProductId(product.getId());
        order.setBuyerId(userId);
        order.setSellerId(product.getSellerId());
        order.setPrice(product.getPrice());
        order.setStatus(TradeOrder.PENDING);
        orderRepository.save(order);
        product.setStatus(Product.LOCKED);
        productRepository.save(product);
        return toVO(order);
    }

    /** 卖家确认交易：订单 PENDING -> COMPLETED，商品 LOCKED -> SOLD */
    @Transactional
    public OrderVO confirm(Long userId, Long orderId) {
        TradeOrder order = requireOrder(orderId);
        if (!order.getSellerId().equals(userId)) {
            throw new BusinessException(403, "只有卖家可以确认交易");
        }
        if (!TradeOrder.PENDING.equals(order.getStatus())) {
            throw new BusinessException(409, "该订单当前状态不可确认");
        }
        order.setStatus(TradeOrder.COMPLETED);
        orderRepository.save(order);
        productRepository.findById(order.getProductId()).ifPresent(p -> {
            if (Product.LOCKED.equals(p.getStatus())) {
                p.setStatus(Product.SOLD);
                productRepository.save(p);
            }
        });
        return toVO(order);
    }

    /** 买/卖任一方取消待确认订单：订单 -> CANCELLED，商品 LOCKED -> ON_SALE */
    @Transactional
    public OrderVO cancel(Long userId, Long orderId) {
        TradeOrder order = requireOrder(orderId);
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new BusinessException(403, "无权操作该订单");
        }
        if (!TradeOrder.PENDING.equals(order.getStatus())) {
            throw new BusinessException(409, "只有待确认的订单可以取消");
        }
        order.setStatus(TradeOrder.CANCELLED);
        orderRepository.save(order);
        productRepository.findById(order.getProductId()).ifPresent(p -> {
            if (Product.LOCKED.equals(p.getStatus())) {
                p.setStatus(Product.ON_SALE);
                productRepository.save(p);
            }
        });
        return toVO(order);
    }

    public List<OrderVO> bought(Long userId) {
        return toVOs(orderRepository.findByBuyerIdOrderByCreatedAtDesc(userId));
    }

    public List<OrderVO> sold(Long userId) {
        return toVOs(orderRepository.findBySellerIdOrderByCreatedAtDesc(userId));
    }

    private TradeOrder requireOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException(404, "订单不存在"));
    }

    private static String generateOrderNo() {
        return "CM" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }

    private OrderVO toVO(TradeOrder order) {
        return toVOs(List.of(order)).get(0);
    }

    private List<OrderVO> toVOs(List<TradeOrder> orders) {
        if (orders.isEmpty()) {
            return List.of();
        }
        Map<Long, Product> productMap = new HashMap<>();
        productRepository.findAllById(orders.stream().map(TradeOrder::getProductId).toList())
                .forEach(p -> productMap.put(p.getId(), p));
        Map<Long, User> userMap = new HashMap<>();
        List<Long> userIds = new ArrayList<>();
        orders.forEach(o -> {
            userIds.add(o.getBuyerId());
            userIds.add(o.getSellerId());
        });
        userRepository.findAllById(userIds).forEach(u -> userMap.put(u.getId(), u));
        List<OrderVO> list = new ArrayList<>();
        for (TradeOrder o : orders) {
            Product p = productMap.get(o.getProductId());
            list.add(new OrderVO(o.getId(), o.getOrderNo(),
                    o.getProductId(), p == null ? "商品已删除" : p.getTitle(),
                    p == null ? null : p.getCoverImage(),
                    o.getBuyerId(), displayName(userMap.get(o.getBuyerId())),
                    o.getSellerId(), displayName(userMap.get(o.getSellerId())),
                    o.getPrice(), o.getStatus(), o.getCreatedAt(), o.getUpdatedAt()));
        }
        return list;
    }

    private static String displayName(User u) {
        if (u == null) return "未知用户";
        return u.getNickname() == null || u.getNickname().isBlank() ? u.getUsername() : u.getNickname();
    }
}
