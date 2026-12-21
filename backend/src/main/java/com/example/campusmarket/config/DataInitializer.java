package com.example.campusmarket.config;

import com.example.campusmarket.entity.Category;
import com.example.campusmarket.entity.Product;
import com.example.campusmarket.entity.TradeOrder;
import com.example.campusmarket.entity.User;
import com.example.campusmarket.repository.CategoryRepository;
import com.example.campusmarket.repository.ProductRepository;
import com.example.campusmarket.repository.TradeOrderRepository;
import com.example.campusmarket.repository.UserRepository;
import com.example.campusmarket.security.PasswordUtil;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 首次启动时初始化演示数据：1 个管理员 + 3 个普通用户、6 个分类、16 件商品与 3 条订单。
 * 仅当 users 表为空时执行，不会覆盖已有数据。
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final TradeOrderRepository orderRepository;

    public DataInitializer(UserRepository userRepository, CategoryRepository categoryRepository,
                           ProductRepository productRepository, TradeOrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();

        User admin = newUser("admin", "admin123", "系统管理员", "ADMIN", "13800000000", now.minusDays(30));
        User xiaolin = newUser("xiaolin", "123456", "林炳鑫", "USER", "13800001111", now.minusDays(20));
        User xiaomei = newUser("xiaomei", "123456", "李梅", "USER", "13800002222", now.minusDays(15));
        User xiaowang = newUser("xiaowang", "123456", "王浩", "USER", "13800003333", now.minusDays(10));
        userRepository.saveAll(List.of(admin, xiaolin, xiaomei, xiaowang));

        Map<String, Long> cat = new LinkedHashMap<>();
        String[] catNames = {"数码电子", "图书教材", "生活用品", "运动户外", "服饰鞋包", "其他"};
        List<Category> categories = new ArrayList<>();
        for (int i = 0; i < catNames.length; i++) {
            Category c = categoryRepository.save(new Category(catNames[i], i + 1));
            cat.put(c.getName(), c.getId());
            categories.add(c);
        }

        List<Product> products = new ArrayList<>();
        products.add(newProduct("iPad Air 5 64G 蓝色 平板", "自用一年，九成新，屏幕无划痕，电池健康度 92%，配原装充电线与包装盒，校内可当面验机。",
                "2100.00", cat.get("数码电子"), xiaomei, "/uploads/seed/seed-01-ipad.png", Product.ON_SALE, null, now.minusDays(1)));
        products.add(newProduct("罗技 M720 多设备无线鼠标", "支持三设备切换，使用半年，按键正常无漂移，附原装接收器。",
                "120.00", cat.get("数码电子"), xiaowang, "/uploads/seed/seed-02-mouse.png", Product.ON_SALE, null, now.minusDays(2)));
        products.add(newProduct("高等数学 同济第七版 上下册", "同济大学第七版上下册，内有少量笔记，不影响正常使用。",
                "25.00", cat.get("图书教材"), xiaolin, "/uploads/seed/seed-03-math.png", Product.ON_SALE, null, now.minusDays(3)));
        products.add(newProduct("大学英语四级真题试卷（近5年）", "近五年四级真题，仅做过前两套，其余全新。",
                "15.00", cat.get("图书教材"), xiaomei, "/uploads/seed/seed-04-cet.png", Product.ON_SALE, null, now.minusDays(4)));
        products.add(newProduct("米家台灯 Pro 护眼灯", "无频闪护眼台灯，亮度可调，九成新，功能一切正常。",
                "95.00", cat.get("生活用品"), xiaowang, "/uploads/seed/seed-05-lamp.png", Product.ON_SALE, null, now.minusDays(5)));
        products.add(newProduct("尤尼克斯羽毛球拍 单支", "尤尼克斯入门进攻拍，4U 规格，已绑线，拍框无磕碰。",
                "160.00", cat.get("运动户外"), xiaolin, "/uploads/seed/seed-06-badminton.png", Product.ON_SALE, null, now.minusDays(6)));
        products.add(newProduct("北面 The North Face 冲锋衣 L码", "黑色 L 码，仅试穿一次，吊牌还在，因尺码不合适转卖。",
                "420.00", cat.get("服饰鞋包"), xiaomei, "/uploads/seed/seed-07-jacket.png", Product.PENDING, null, now.minusHours(1)));
        products.add(newProduct("宿舍小冰箱 45L", "45L 宿舍小冰箱，制冷正常，毕业出，需要自提。",
                "330.00", cat.get("生活用品"), xiaowang, "/uploads/seed/seed-08-fridge.png", Product.REJECTED,
                "商品描述信息不足，请补充成色与实物照片后重新提交", now.minusDays(2)));
        products.add(newProduct("极米 Z6X 家用投影仪", "Z6X 家用投影仪，使用一年，功能正常，赠送幕布。",
                "1500.00", cat.get("数码电子"), xiaowang, "/uploads/seed/seed-09-projector.png", Product.SOLD, null, now.minusDays(5)));
        products.add(newProduct("瑜伽垫 10mm 加厚", "10mm 加厚防滑瑜伽垫，使用过几次，已清洗干净。",
                "40.00", cat.get("运动户外"), xiaomei, "/uploads/seed/seed-10-yoga.png", Product.OFF_SHELF, null, now.minusDays(7)));
        products.add(newProduct("樱桃机械键盘 红轴 87键", "红轴 87 键，使用半年，键帽无打油，USB 接口即插即用。",
                "180.00", cat.get("数码电子"), xiaolin, "/uploads/seed/seed-11-keyboard.png", Product.LOCKED, null, now.minusDays(1)));
        products.add(newProduct("九阳电煮锅 1.5L", "1.5L 多功能电煮锅，宿舍神器，九成新。",
                "55.00", cat.get("生活用品"), xiaowang, "/uploads/seed/seed-12-cooker.png", Product.ON_SALE, null, now.minusDays(8)));
        products.add(newProduct("优衣库牛仔外套 M码", "M 码，全新带吊牌，尺码买大了所以转卖。",
                "70.00", cat.get("服饰鞋包"), xiaomei, "/uploads/seed/seed-13-denim.png", Product.ON_SALE, null, now.minusDays(9)));
        products.add(newProduct("全新未拆封 蓝牙耳机", "全新未拆封蓝牙耳机，多买了一副，低价出。",
                "89.00", cat.get("数码电子"), xiaowang, "/uploads/seed/seed-14-earphone.png", Product.ON_SALE, null, now.minusHours(10)));
        products.add(newProduct("《计算机网络：自顶向下方法》第8版", "第 8 版，几乎全新，仅翻看过目录。",
                "48.00", cat.get("图书教材"), xiaolin, "/uploads/seed/seed-15-network.png", Product.ON_SALE, null, now.minusDays(11)));
        products.add(newProduct("迪卡侬计数跳绳", "迪卡侬计数跳绳，使用两次，绳长约 3 米可调。",
                "12.00", cat.get("运动户外"), xiaomei, "/uploads/seed/seed-16-ropes.png", Product.ON_SALE, null, now.minusDays(12)));
        productRepository.saveAll(products);

        // 已完成订单：极米投影仪（王浩 -> 林炳鑫）
        addOrder(products.get(8), xiaolin, xiaowang, TradeOrder.COMPLETED, now.minusDays(4));
        // 待确认订单：机械键盘（林炳鑫 -> 李梅）
        addOrder(products.get(10), xiaomei, xiaolin, TradeOrder.PENDING, now.minusHours(5));
        // 已取消订单：瑜伽垫（李梅 -> 王浩）
        addOrder(products.get(9), xiaowang, xiaomei, TradeOrder.CANCELLED, now.minusDays(6));
    }

    private User newUser(String username, String rawPassword, String nickname, String role, String phone, LocalDateTime time) {
        User u = new User();
        u.setUsername(username);
        u.setPassword(PasswordUtil.encode(rawPassword));
        u.setNickname(nickname);
        u.setRole(role);
        u.setPhone(phone);
        u.setEnabled(true);
        u.setCreatedAt(time);
        return u;
    }

    private Product newProduct(String title, String description, String price, Long categoryId, User seller,
                               String cover, String status, String rejectReason, LocalDateTime time) {
        Product p = new Product();
        p.setTitle(title);
        p.setDescription(description);
        p.setPrice(new BigDecimal(price));
        p.setCategoryId(categoryId);
        p.setSellerId(seller.getId());
        p.setCoverImage(cover);
        p.setStatus(status);
        p.setRejectReason(rejectReason);
        p.setCreatedAt(time);
        return p;
    }

    private void addOrder(Product product, User buyer, User seller, String status, LocalDateTime time) {
        TradeOrder o = new TradeOrder();
        o.setOrderNo("CM" + time.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", Math.abs(product.getId() * 137 % 10000)));
        o.setProductId(product.getId());
        o.setBuyerId(buyer.getId());
        o.setSellerId(seller.getId());
        o.setPrice(product.getPrice());
        o.setStatus(status);
        o.setCreatedAt(time);
        TradeOrder saved = orderRepository.save(o);
        saved.setUpdatedAt(status.equals(TradeOrder.PENDING) ? time : time.plusDays(1));
    }
}
