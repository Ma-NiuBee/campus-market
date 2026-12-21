# 校园二手交易平台（Campus Market）

> JavaEE 企业级开发 · 期末考查项目  
> 前端 **Vue 3 + Vue Router + Axios + ECharts**，后端 **Spring Boot 4.1.1 + Spring Data JPA + MySQL 8**，前后端分离、RESTful JSON 交互。

一个面向校园的二手闲置交易系统：同学可以发布闲置并上传实物图，管理员审核通过后自动上架；买家可按关键词、分类、价格区间与排序组合检索，下单后商品被锁定，卖家确认完成交易；管理员还可以管理用户、查看 ECharts 数据看板并导出商品 CSV。

---

## 一、技术栈

| 层次 | 技术 / 版本 | 说明 |
| --- | --- | --- |
| 前端框架 | Vue 3.5.13 + Vite 6.0.7 | `<script setup>` 单文件组件、组件化拆分 |
| 路由 | Vue Router 4.5.0 | 历史模式路由 + `beforeEach` 全局守卫 + `meta.requiresAdmin` |
| 请求库 | Axios 1.7.9 | 统一实例、请求拦截器自动携带 JWT、响应拦截器统一解包与 401 处理 |
| 图表 | ECharts 5.5.1 | 管理员数据看板：柱状图、环形图、饼图 |
| 后端框架 | Spring Boot 4.1.1（Java 21） | `spring-boot-starter-webmvc`、Validation |
| 持久层 | Spring Data JPA / Hibernate 7 | 实体注解映射、`ddl-auto: update`、派生查询 + JPQL |
| 数据库 | MySQL 8.0.44 | 库名 `campus_market`，字符集 `utf8mb4` |
| 鉴权 | JWT（HMAC-SHA256）+ 拦截器 | 无状态令牌，7 天过期；自定义 `AuthInterceptor` 校验登录与 ADMIN 角色 |
| 构建 | Maven 3.9.16 / npm 11 | `mvn package` 生成可执行 jar；`npm run dev` 启动 Vite |

## 二、功能清单

### 基础功能（80 分）

- **注册 / 登录 / 退出**：注册校验用户名格式与两次密码一致；密码采用随机盐 + SHA-256 哈希存储（不保存明文）；登录返回 JWT 与用户信息；退出登录清除本地令牌。
- **角色权限（RBAC）**：`ADMIN` 管理员 / `USER` 普通用户；管理后台仅管理员可见，前端路由守卫拦截 + 后端拦截器二次校验。
- **闲置发布**：标题、分类、价格、描述、图片上传；新增/编辑后进入“待审核”，管理员通过后自动上架；被驳回可查看原因并修改重提。
- **我的发布**：查看自己发布的全部商品与状态，支持下架、重新上架、编辑。
- **商品浏览与检索**：关键词（标题/描述模糊匹配）、分类、价格区间、排序（最新 / 价格升序 / 价格降序）+ 后端真分页（默认每页 8 条）。
- **商品详情与下单**：确认弹窗后创建订单，商品状态变为“交易中（LOCKED）”；卖家确认完成交易，买家或卖家可在完成前取消订单，商品状态自动回退为“在售”。
- **我的订单**：分“我买到的 / 我卖出的”两个页签，展示订单号、商品、买卖双方、价格、状态与操作。

### 进阶加分项（4 项）

1. **RBAC 多角色权限 + JWT 鉴权 + 前端路由守卫**：登录后令牌存 `localStorage`，Axios 请求拦截器统一加 `Authorization: Bearer <token>`；无令牌访问受保护页面时被 `router.beforeEach` 重定向到 `/login?redirect=...`；后端 `AuthInterceptor` 对 `/api/admin/**` 校验 `ADMIN` 角色，越权返回 403，未登录/令牌失效返回 401。
2. **多条件搜索 + 后端分页 + 前端分页器**：`GET /api/products?keyword=&categoryId=&minPrice=&maxPrice=&sort=&page=&size=`，后端使用 JPA `Specification` + `PageRequest` 返回 `PageResult`（`content / totalElements / totalPages / page / size`），前端封装通用 `Pager` 组件。
3. **ECharts 统计看板**：管理员可见 4 个图表——各分类商品数量（柱状图）、商品状态分布（环形图）、订单状态分布（饼图）、待审核与在售对比（柱状图），数据来自 `GET /api/admin/stats`。
4. **文件上传预览 + CSV 导出**：发布页选择本地图片后即时上传并渲染预览（jpg/png/gif/webp，≤ 5MB）；管理后台支持“导出商品 CSV”（UTF-8 BOM，Excel 可直接打开）。

### 附加实现

- 全局异常处理 `@RestControllerAdvice`：参数校验、业务异常统一返回 `{code, message, data}`。
- 管理员用户管理：按用户名/昵称搜索、分页、禁用/启用账号；被禁用账号无法登录。
- 演示数据初始化 `DataInitializer`：首次启动自动创建 6 个分类、4 个演示账号、16 件商品、3 笔订单；封面图由 `tools/gen_seed_covers.py` 生成，不依赖外部图片素材。

## 三、项目结构

```text
campus-market/
├── backend/                              # Spring Boot 后端
│   ├── pom.xml
│   ├── uploads/seed/                     # 演示商品封面图（随仓库提交）
│   └── src/main/
│       ├── java/com/example/campusmarket/
│       │   ├── CampusMarketApplication.java
│       │   ├── common/                   # ApiResponse / PageResult / 业务异常 / 全局异常处理
│       │   ├── config/                   # DataInitializer（种子数据）、WebConfig（拦截器注册）
│       │   ├── controller/               # Auth / Product / SellerProduct / Order / Category / File / Admin
│       │   ├── dto/                      # 请求与视图对象
│       │   ├── entity/                   # User / Category / Product / TradeOrder
│       │   ├── repository/               # Spring Data JPA 仓库
│       │   ├── security/                 # JwtUtil / PasswordUtil / AuthInterceptor / AuthContext
│       │   └── service/                  # AuthService / ProductService / OrderService / AdminService / FileStorageService
│       └── resources/application.yml
├── frontend/                             # Vue 3 前端
│   ├── package.json
│   ├── vite.config.js                    # dev server 5173，代理 /api、/uploads → 8080
│   └── src/
│       ├── api/                          # http.js（Axios 实例与拦截器）、modules.js（全部接口函数）
│       ├── components/                   # AppHeader.vue、ProductCard.vue、Pager.vue
│       ├── router/index.js               # 路由表 + 登录守卫 + 管理员守卫
│       ├── utils/auth.js                  # localStorage 令牌、用户信息与角色判断
│       ├── utils/format.js               # 状态字典与时间格式化
│       └── views/                        # Login / Register / Home / ProductDetail / Publish / MyProducts / MyOrders
│           └── admin/                    # AdminLayout / AdminProducts / AdminUsers / AdminStats
├── sql/
│   ├── 01_init_database.sql              # 建库、建应用账号
│   └── 02_schema.sql                     # 表结构（mysqldump --no-data）
├── docs/
│   ├── architecture.png                  # 系统架构图
│   ├── 答辩要点.md                        # 答辩速记（业务流程、亮点、可能被问到的问题）
│   └── screenshots/                      # README 中引用的运行截图
├── tools/gen_seed_covers.py              # 生成演示商品封面图
└── README.md
```

## 四、快速开始

环境要求：JDK 21、Maven 3.9+、Node.js 18+、MySQL 8.x。

```bash
# 1) 初始化数据库（root 执行；会创建库 campus_market 与账号 market / market123）
mysql -u root -p < sql/01_init_database.sql
# 可选：导入表结构（不执行也可以，后端启动时 Hibernate 会按实体自动建表）
mysql -u root -p campus_market < sql/02_schema.sql

# 2) 启动后端（默认 8080 端口）
cd backend
mvn -DskipTests package
java -Dfile.encoding=UTF-8 -jar target/campus-market-backend-1.0.0.jar

# 3) 启动前端（默认 5173 端口，已配置 /api、/uploads 代理到 8080）
cd ../frontend
npm install
npm run dev
```

浏览器访问 <http://127.0.0.1:5173>。数据库连接配置在 `backend/src/main/resources/application.yml`，如本机密码不同请自行修改。

### 演示账号

| 角色 | 用户名 | 密码 | 说明 |
| --- | --- | --- | --- |
| 管理员 | `admin` | `admin123` | 登录后导航栏出现“管理后台” |
| 普通用户（买家） | `xiaolin` | `123456` | 昵称“林炳鑫”，可下单购买、发布闲置 |
| 普通用户（卖家） | `xiaomei` | `123456` | 昵称“李梅”，有商品与订单 |
| 普通用户 | `xiaowang` | `123456` | 昵称“王浩” |
| 注册新用户 | 自行注册 | — | 登录页也可点击“立即注册” |

> 首次启动后端会由 `DataInitializer` 自动写入演示数据（仅当 `users` 表为空时执行）。

## 五、接口一览

统一返回结构：`{ "code": 200, "message": "ok", "data": ... }`；未登录 / 令牌失效返回 HTTP 401，越权返回 403，参数错误返回 400。

| 模块 | 方法 | 路径 | 是否需登录 | 说明 |
| --- | --- | --- | --- | --- |
| 认证 | POST | `/api/auth/register` | 否 | 注册（username / password / nickname / phone） |
| 认证 | POST | `/api/auth/login` | 否 | 登录，返回 `{token, user}` |
| 认证 | GET | `/api/auth/me` | 是 | 当前登录用户信息 |
| 分类 | GET | `/api/categories` | 否 | 全部分类 |
| 商品 | GET | `/api/products` | 否 | 多条件检索 + 排序 + 分页（keyword/categoryId/minPrice/maxPrice/sort/page/size） |
| 商品 | GET | `/api/products/{id}` | 否 | 商品详情 |
| 文件 | POST | `/api/files/upload` | 是 | 上传图片（multipart `file`，≤5MB），返回访问地址 `/uploads/xxx.png` |
| 卖家 | GET | `/api/seller/products` | 是 | 我的发布列表 |
| 卖家 | POST | `/api/seller/products` | 是 | 发布商品（进入待审核） |
| 卖家 | PUT | `/api/seller/products/{id}` | 是 | 编辑商品（重新进入待审核） |
| 卖家 | POST | `/api/seller/products/{id}/offshelf` | 是 | 下架 |
| 卖家 | POST | `/api/seller/products/{id}/onshelf` | 是 | 重新上架 |
| 订单 | POST | `/api/orders` | 是 | 下单（productId），商品变 LOCKED |
| 订单 | GET | `/api/orders/bought` | 是 | 我买到的订单 |
| 订单 | GET | `/api/orders/sold` | 是 | 我卖出的订单 |
| 订单 | POST | `/api/orders/{id}/confirm` | 是（卖家） | 确认完成交易 |
| 订单 | POST | `/api/orders/{id}/cancel` | 是 | 取消订单，商品回退在售 |
| 管理 | GET | `/api/admin/products` | ADMIN | 商品审核列表（status / keyword / page / size） |
| 管理 | POST | `/api/admin/products/{id}/approve` | ADMIN | 审核通过 → 在售 |
| 管理 | POST | `/api/admin/products/{id}/reject` | ADMIN | 驳回（需 reason）→ 已驳回 |
| 管理 | GET | `/api/admin/users` | ADMIN | 用户列表（keyword / page / size） |
| 管理 | POST | `/api/admin/users/{id}/toggle` | ADMIN | 禁用 / 启用账号 |
| 管理 | GET | `/api/admin/stats` | ADMIN | 看板统计（用户数、商品数、订单数、分类分布、状态分布） |
| 管理 | GET | `/api/admin/products/export` | ADMIN | 导出商品 CSV |

## 六、数据库表概览

| 表名 | 说明 | 关键字段 |
| --- | --- | --- |
| `users` | 用户 | `id`、`username`（唯一）、`password`（16 字节随机盐 + SHA-256 哈希，格式 `salt$hash`）、`nickname`、`phone`、`role`（ADMIN/USER）、`enabled`、`created_at` |
| `categories` | 商品分类 | `id`、`name`（唯一）、`sort_order` |
| `products` | 商品 | `id`、`title`、`description`、`price`、`category_id`、`seller_id`、`cover_image`、`status`（PENDING/ON_SALE/REJECTED/OFF_SHELF/LOCKED/SOLD）、`reject_reason`、`created_at`、`updated_at` |
| `orders` | 订单 | `id`、`order_no`（唯一）、`product_id`、`buyer_id`、`seller_id`、`price`、`status`（PENDING/COMPLETED/CANCELLED）、`created_at`、`updated_at` |

> 表结构由 JPA 实体生成，完整 DDL 见 `sql/02_schema.sql`；种子数据由后端 `DataInitializer` 自动写入。数据库表概览与架构图见 [docs/architecture.png](docs/architecture.png)。

## 七、运行截图

### 1. 登录与注册

| 空表单校验（前端） | 密码错误 401（后端 + Axios 拦截器统一提示） |
| --- | --- |
| ![空表单校验](docs/screenshots/01-login-validation.jpg) | ![密码错误](docs/screenshots/02-login-wrong.jpg) |

### 2. 首页、多条件检索与商品详情

| 首页（最新发布，分页 1/2） | 分类 + 价格区间 + 价格升序 |
| --- | --- |
| ![首页](docs/screenshots/03-home.jpg) | ![多条件筛选](docs/screenshots/04-home-filter.jpg) |

| 商品详情 | 下单成功（商品变为“交易中”） |
| --- | --- |
| ![商品详情](docs/screenshots/05-product-detail.jpg) | ![下单成功](docs/screenshots/06-order-success.jpg) |

### 3. 发布闲置、图片上传与订单流转

| 发布闲置（图片上传并即时预览） | 我的发布（待审核 / 在售 / 交易中） |
| --- | --- |
| ![发布闲置](docs/screenshots/07-publish-form.jpg) | ![我的发布](docs/screenshots/08-my-products.jpg) |

| 卖家“我卖出的”订单（待确认） | 确认完成交易后订单变为已完成 |
| --- | --- |
| ![我卖出的](docs/screenshots/13-orders-sold.jpg) | ![订单完成](docs/screenshots/14-order-completed.jpg) |

### 4. 管理后台（RBAC + 审核 + 用户管理 + ECharts 看板）

| 商品审核（待审核 2 条） | 驳回弹窗 |
| --- | --- |
| ![商品审核](docs/screenshots/09-admin-audit.jpg) | ![驳回弹窗](docs/screenshots/10-admin-reject.jpg) |

| 用户管理 | ECharts 数据看板 |
| --- | --- |
| ![用户管理](docs/screenshots/11-admin-users.jpg) | ![数据看板](docs/screenshots/12-admin-stats.jpg) |

## 八、开发与提交记录

项目按开发阶段分多次提交（详见 `git log --oneline --graph`）：

| 阶段 | 提交内容 |
| --- | --- |
| ① 初始化 | 仓库结构、`.gitignore`、后端 Maven 工程骨架 |
| ② 后端数据层 | 实体、枚举、DTO、Repository、统一响应与异常处理 |
| ③ 后端业务层 | JWT 鉴权与拦截器、认证/商品/订单/上传/管理 Service 与 Controller |
| ④ 演示数据 | `DataInitializer` 种子数据、商品封面图生成脚本 |
| ⑤ 前端 | Vue3 页面、组件、路由守卫、Axios 封装、ECharts 图表 |
| ⑥ 文档与收尾 | README、SQL、架构图、答辩要点 |

## 九、常见问题

- **数据库连不上**：确认 MySQL 已启动，`application.yml` 中的账号密码、库名与 `sql/01_init_database.sql` 一致。
- **图片无法显示**：后端运行目录下需要有 `uploads/`（首次启动自动创建；种子图片位于 `backend/uploads/seed/`）。前端通过 Vite 代理访问 `/uploads/**`。
- **端口被占用**：后端默认 8080、前端默认 5173，可在 `application.yml` 和 `vite.config.js` 中修改。
- **令牌失效 / 401**：重新登录即可；`app.jwt.expire-hours` 默认 168 小时。
- **仅用于课程实验**：JWT 密钥与数据库口令均为演示配置，生产环境应改为环境变量或配置中心注入。
