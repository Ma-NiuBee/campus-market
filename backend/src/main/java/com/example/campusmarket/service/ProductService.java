package com.example.campusmarket.service;

import com.example.campusmarket.common.BusinessException;
import com.example.campusmarket.common.PageResult;
import com.example.campusmarket.dto.ProductDtos.ProductRequest;
import com.example.campusmarket.dto.ProductDtos.ProductVO;
import com.example.campusmarket.entity.Category;
import com.example.campusmarket.entity.Product;
import com.example.campusmarket.entity.User;
import com.example.campusmarket.repository.CategoryRepository;
import com.example.campusmarket.repository.ProductRepository;
import com.example.campusmarket.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProductService {

    public static final Map<String, String> STATUS_LABELS = Map.of(
            Product.PENDING, "待审核",
            Product.ON_SALE, "在售",
            Product.REJECTED, "已驳回",
            Product.OFF_SHELF, "已下架",
            Product.LOCKED, "交易中",
            Product.SOLD, "已售出");

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository,
                          UserRepository userRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    /** 公开商品列表：仅展示在售商品，支持多条件筛选、排序与后端分页。 */
    public PageResult<ProductVO> searchPublic(String keyword, Long categoryId, BigDecimal minPrice,
                                             BigDecimal maxPrice, String sort, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 50);
        Specification<Product> spec = (root, query, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            ps.add(cb.equal(root.get("status"), Product.ON_SALE));
            if (keyword != null && !keyword.isBlank()) {
                String like = "%" + keyword.trim().toLowerCase() + "%";
                ps.add(cb.or(cb.like(cb.lower(root.get("title")), like),
                        cb.like(cb.lower(root.get("description")), like)));
            }
            if (categoryId != null) {
                ps.add(cb.equal(root.get("categoryId"), categoryId));
            }
            if (minPrice != null) {
                ps.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                ps.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }
            return cb.and(ps.toArray(new Predicate[0]));
        };
        Sort sortObj = switch (sort == null ? "" : sort) {
            case "priceAsc" -> Sort.by(Sort.Direction.ASC, "price");
            case "priceDesc" -> Sort.by(Sort.Direction.DESC, "price");
            default -> Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id"));
        };
        Page<Product> p = productRepository.findAll(spec, PageRequest.of(safePage - 1, safeSize, sortObj));
        return new PageResult<>(toVOs(p.getContent()), p.getTotalElements(), p.getTotalPages(),
                p.getNumber() + 1, p.getSize());
    }

    public ProductVO detail(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "商品不存在或已被删除"));
        return toVO(product);
    }

    public List<ProductVO> listMine(Long userId) {
        return toVOs(productRepository.findBySellerIdOrderByCreatedAtDesc(userId));
    }

    @Transactional
    public ProductVO create(Long userId, ProductRequest req) {
        requireCategory(req.categoryId());
        Product product = new Product();
        apply(product, req);
        product.setSellerId(userId);
        product.setStatus(Product.PENDING);
        product.setRejectReason(null);
        return toVO(productRepository.save(product));
    }

    @Transactional
    public ProductVO update(Long userId, Long id, ProductRequest req) {
        Product product = requireOwned(userId, id);
        Set<String> editable = Set.of(Product.PENDING, Product.REJECTED, Product.OFF_SHELF);
        if (!editable.contains(product.getStatus())) {
            throw new BusinessException(409, "当前状态的商品不可编辑");
        }
        requireCategory(req.categoryId());
        apply(product, req);
        product.setStatus(Product.PENDING);
        product.setRejectReason(null);
        return toVO(productRepository.save(product));
    }

    /** 卖家下架：仅在售商品可下架 */
    @Transactional
    public ProductVO offShelf(Long userId, Long id) {
        Product product = requireOwned(userId, id);
        if (!Product.ON_SALE.equals(product.getStatus())) {
            throw new BusinessException(409, "只有在售商品可以下架");
        }
        product.setStatus(Product.OFF_SHELF);
        return toVO(productRepository.save(product));
    }

    /** 卖家重新上架：已下架商品直接恢复在售（此前已通过审核） */
    @Transactional
    public ProductVO onShelf(Long userId, Long id) {
        Product product = requireOwned(userId, id);
        if (!Product.OFF_SHELF.equals(product.getStatus())) {
            throw new BusinessException(409, "只有已下架商品可以重新上架");
        }
        product.setStatus(Product.ON_SALE);
        return toVO(productRepository.save(product));
    }

    // ---------------- 管理员 ----------------

    public PageResult<ProductVO> adminList(String status, String keyword, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        Specification<Product> spec = (root, query, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            if (status != null && !status.isBlank()) {
                ps.add(cb.equal(root.get("status"), status.trim()));
            }
            if (keyword != null && !keyword.isBlank()) {
                ps.add(cb.like(cb.lower(root.get("title")), "%" + keyword.trim().toLowerCase() + "%"));
            }
            return cb.and(ps.toArray(new Predicate[0]));
        };
        Pageable pageable = PageRequest.of(safePage - 1, safeSize,
                Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id")));
        Page<Product> p = productRepository.findAll(spec, pageable);
        return new PageResult<>(toVOs(p.getContent()), p.getTotalElements(), p.getTotalPages(),
                p.getNumber() + 1, p.getSize());
    }

    @Transactional
    public ProductVO approve(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "商品不存在"));
        if (!Product.PENDING.equals(product.getStatus())) {
            throw new BusinessException(409, "只有待审核商品可以通过审核");
        }
        product.setStatus(Product.ON_SALE);
        product.setRejectReason(null);
        return toVO(productRepository.save(product));
    }

    @Transactional
    public ProductVO reject(Long id, String reason) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "商品不存在"));
        if (!Product.PENDING.equals(product.getStatus())) {
            throw new BusinessException(409, "只有待审核商品可以驳回");
        }
        product.setStatus(Product.REJECTED);
        product.setRejectReason(reason);
        return toVO(productRepository.save(product));
    }

    /** 导出全部商品为 CSV 文本（UTF-8 BOM 由控制器添加） */
    public String exportCsv() {
        List<Product> products = productRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        Map<Long, String> categoryNames = categoryRepository.findAll().stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));
        Map<Long, String> usernames = userRepository.findAll().stream().collect(Collectors.toMap(
                User::getId, u -> u.getNickname() == null || u.getNickname().isBlank() ? u.getUsername() : u.getNickname()));
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        StringBuilder sb = new StringBuilder();
        sb.append("商品ID,标题,分类,卖家,价格,状态,创建时间\r\n");
        for (Product p : products) {
            sb.append(p.getId()).append(',')
                    .append(csv(p.getTitle())).append(',')
                    .append(csv(categoryNames.getOrDefault(p.getCategoryId(), ""))).append(',')
                    .append(csv(usernames.getOrDefault(p.getSellerId(), ""))).append(',')
                    .append(p.getPrice()).append(',')
                    .append(STATUS_LABELS.getOrDefault(p.getStatus(), p.getStatus())).append(',')
                    .append(p.getCreatedAt().format(fmt)).append("\r\n");
        }
        return sb.toString();
    }

    private static String csv(String value) {
        if (value == null) return "";
        String v = value.replace("\"", "\"\"");
        return "\"" + v + "\"";
    }

    // ---------------- 内部工具 ----------------

    private Product requireOwned(Long userId, Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "商品不存在"));
        if (!product.getSellerId().equals(userId)) {
            throw new BusinessException(403, "只能操作自己发布的商品");
        }
        return product;
    }

    private void requireCategory(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new BusinessException(400, "所选分类不存在");
        }
    }

    private void apply(Product product, ProductRequest req) {
        product.setTitle(req.title().trim());
        product.setDescription(req.description().trim());
        product.setPrice(req.price());
        product.setCategoryId(req.categoryId());
        String cover = req.coverImage() == null ? "" : req.coverImage().trim();
        product.setCoverImage(cover.isEmpty() ? null : cover);
    }

    private ProductVO toVO(Product p) {
        return toVOs(List.of(p)).get(0);
    }

    private List<ProductVO> toVOs(List<Product> products) {
        if (products.isEmpty()) {
            return List.of();
        }
        Set<Long> categoryIds = products.stream().map(Product::getCategoryId).collect(Collectors.toSet());
        Set<Long> sellerIds = products.stream().map(Product::getSellerId).collect(Collectors.toSet());
        Map<Long, String> categoryNames = new HashMap<>();
        categoryRepository.findAllById(categoryIds).forEach(c -> categoryNames.put(c.getId(), c.getName()));
        Map<Long, String> sellerNames = new HashMap<>();
        userRepository.findAllById(sellerIds).forEach(u -> sellerNames.put(u.getId(),
                u.getNickname() == null || u.getNickname().isBlank() ? u.getUsername() : u.getNickname()));
        List<ProductVO> list = new ArrayList<>(products.size());
        for (Product p : products) {
            list.add(new ProductVO(p.getId(), p.getTitle(), p.getDescription(), p.getPrice(),
                    p.getCategoryId(), categoryNames.getOrDefault(p.getCategoryId(), "未分类"),
                    p.getSellerId(), sellerNames.getOrDefault(p.getSellerId(), "未知用户"),
                    p.getCoverImage(), p.getStatus(), p.getRejectReason(),
                    p.getCreatedAt(), p.getUpdatedAt()));
        }
        return list;
    }
}
