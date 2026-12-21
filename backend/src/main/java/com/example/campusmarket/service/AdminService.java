package com.example.campusmarket.service;

import com.example.campusmarket.common.BusinessException;
import com.example.campusmarket.common.PageResult;
import com.example.campusmarket.dto.AuthDtos.UserVO;
import com.example.campusmarket.dto.StatsDtos.ChartItem;
import com.example.campusmarket.dto.StatsDtos.StatsVO;
import com.example.campusmarket.entity.Category;
import com.example.campusmarket.entity.Product;
import com.example.campusmarket.entity.TradeOrder;
import com.example.campusmarket.entity.User;
import com.example.campusmarket.repository.CategoryRepository;
import com.example.campusmarket.repository.ProductRepository;
import com.example.campusmarket.repository.TradeOrderRepository;
import com.example.campusmarket.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final TradeOrderRepository orderRepository;
    private final CategoryRepository categoryRepository;

    public AdminService(UserRepository userRepository, ProductRepository productRepository,
                        TradeOrderRepository orderRepository, CategoryRepository categoryRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.categoryRepository = categoryRepository;
    }

    public PageResult<UserVO> listUsers(String keyword, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        var pageable = PageRequest.of(safePage - 1, safeSize, Sort.by(Sort.Direction.ASC, "id"));
        Page<User> result;
        if (keyword == null || keyword.isBlank()) {
            result = userRepository.findAll(pageable);
        } else {
            result = userRepository.findByUsernameContainingIgnoreCaseOrNicknameContainingIgnoreCase(
                    keyword.trim(), keyword.trim(), pageable);
        }
        List<UserVO> content = result.getContent().stream().map(AuthService::toVO).toList();
        return new PageResult<>(content, result.getTotalElements(), result.getTotalPages(),
                result.getNumber() + 1, result.getSize());
    }

    /** 启用 / 禁用普通用户；管理员账号不允许被禁用 */
    @Transactional
    public UserVO toggleUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));
        if ("ADMIN".equals(user.getRole())) {
            throw new BusinessException(400, "不能禁用管理员账号");
        }
        user.setEnabled(!Boolean.TRUE.equals(user.getEnabled()));
        return AuthService.toVO(userRepository.save(user));
    }

    public StatsVO stats() {
        long userCount = userRepository.count();
        long productCount = productRepository.count();
        long orderCount = orderRepository.count();
        long onSaleCount = productRepository.countByStatus(Product.ON_SALE);
        long pendingAuditCount = productRepository.countByStatus(Product.PENDING);

        List<ChartItem> categoryStats = new ArrayList<>();
        for (Category c : categoryRepository.findAllByOrderBySortOrderAscIdAsc()) {
            long count = productRepository.countByCategoryId(c.getId());
            if (count > 0) {
                categoryStats.add(new ChartItem(c.getName(), count));
            }
        }
        List<ChartItem> productStatusStats = new ArrayList<>();
        for (String status : new String[]{Product.PENDING, Product.ON_SALE, Product.REJECTED,
                Product.OFF_SHELF, Product.LOCKED, Product.SOLD}) {
            productStatusStats.add(new ChartItem(ProductService.STATUS_LABELS.get(status),
                    productRepository.countByStatus(status)));
        }
        List<ChartItem> orderStatusStats = List.of(
                new ChartItem("待确认", orderRepository.countByStatus(TradeOrder.PENDING)),
                new ChartItem("已完成", orderRepository.countByStatus(TradeOrder.COMPLETED)),
                new ChartItem("已取消", orderRepository.countByStatus(TradeOrder.CANCELLED)));

        return new StatsVO(userCount, productCount, orderCount, onSaleCount, pendingAuditCount,
                categoryStats, productStatusStats, orderStatusStats);
    }
}
