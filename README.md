# WMS 仓库管理系统

基于 Web 的现代仓库管理系统（WMS），采用前后端分离架构，解决库存不对称、批次追溯难、拣货效率低等仓储管理痛点。

## 功能概览

- **数据大屏** — 实时库存概览、出入库统计图表、库存分布可视化
- **入库管理** — 入库单创建、审核（通过/拒绝）、多条件检索
- **出库管理** — 出库单创建、审核、状态追踪
- **库存查询** — 实时库存查询，支持按产品/库位筛选
- **借出还库** — 借出登记、归还登记、部分归还、逾期追踪
- **盘点管理** — 盘点任务创建、账面/实盘对比、差异调整
- **基础数据** — 产品类别（树形层级）、产品信息、库位管理
- **权限管理** — RBAC 角色权限体系，6 个预置角色，50+ 细粒度权限
- **角色切换** — 管理员可切换角色预览不同权限视图
- **主题切换** — 工业风暗色主题（默认），支持一键切换亮色模式

## 技术栈

| 层级 | 技术 |
|------|------|
| **前端** | Vue 3、Vite、Vue Router、Pinia、Axios |
| **UI 组件** | Element Plus 2.5 |
| **图表** | ECharts 5.5 |
| **后端** | Spring Boot 3.2、MyBatis-Plus 3.5 |
| **数据库** | MySQL 8.x |
| **API 文档** | Knife4j (Swagger) |
| **语言** | Java 17、JavaScript (ES Module) |

## 快速开始

### 环境要求

- JDK 17+
- Node.js 18+
- MySQL 8.x
- Maven 3.8+

### 1. 数据库初始化

```bash
# 创建数据库并导入表结构和初始数据
mysql -u root -p < warehouse_db.sql
```

默认数据库名 `warehouse_db`，字符集 `utf8mb4`。初始数据包含 6 个用户、9 个产品、6 个库位及示例单据。

### 2. 后端启动

```bash
cd wms-server
# 修改 src/main/resources/application.yml 中的数据库连接信息（如需要）
mvn clean spring-boot:run
```

后端默认运行在 `http://localhost:8080`，API 文档地址 `http://localhost:8080/doc.html`。

### 3. 前端启动

```bash
cd wms-web
npm install
npm run dev
```

前端开发服务器运行在 `http://localhost:3000`，自动代理 `/api` 请求到后端。

### 4. 登录

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 系统管理员 | `admin` | `admin123` |
| 仓库管理员 | `warehouse` | `admin123` |
| 采购人员 | `purchaser` | `admin123` |
| 销售人员 | `sales` | `admin123` |
| 借用人员 | `borrower` | `admin123` |
| 管理层 | `manager` | `admin123` |

## 项目结构

```
v2/
├── wms-server/                    # Spring Boot 后端
│   └── src/main/java/com/wms/
│       ├── config/                # 拦截器、CORS、MyBatis-Plus 配置
│       ├── common/                # 统一响应、异常处理、工具类
│       └── module/
│           ├── dashboard/         # 数据大屏
│           ├── base/              # 基础数据（类别/产品/库位）
│           ├── inbound/           # 入库管理
│           ├── outbound/          # 出库管理
│           ├── stock/             # 库存/借出/盘点
│           └── system/            # 用户/角色/权限
├── wms-web/                       # Vue 3 前端
│   └── src/
│       ├── api/                   # API 请求模块
│       ├── components/            # 布局组件
│       ├── router/                # 路由配置
│       ├── stores/                # Pinia 状态管理
│       ├── styles/                # 全局样式与主题变量
│       └── views/                 # 页面视图
│           ├── Login/             # 登录页
│           ├── Dashboard/         # 数据大屏
│           ├── Inbound/           # 入库管理
│           ├── Outbound/          # 出库管理
│           ├── Stock/             # 库存/借出/盘点
│           ├── Base/              # 基础数据
│           └── System/            # 系统管理
└── warehouse_db.sql               # 数据库初始化脚本
```

## 路由一览

| 路径 | 页面 | 所需权限 |
|------|------|----------|
| `/login` | 登录 | — |
| `/dashboard` | 数据大屏 | —（登录即可访问） |
| `/inbound/order` | 入库管理 | `inbound:order:list` |
| `/outbound/order` | 出库管理 | `outbound:order:list` |
| `/stock/current` | 库存查询 | `query:stock` |
| `/stock/borrow` | 借出还库 | `borrow:record:list` |
| `/stock/check` | 盘点管理 | `check:task:list` |
| `/base/category` | 产品类别 | `base:category:list` |
| `/base/product` | 产品信息 | `base:product:list` |
| `/base/location` | 库位管理 | `base:location:list` |
| `/system/user` | 用户管理 | `sys:user:list` |
| `/system/role` | 角色管理 | `sys:role:list` |

## 设计风格

采用 **工业控制台** 美学方向：

- 暗色主题（默认），侧栏常暗 + 主区明暗切换
- 琥珀橙 `#f0a500` 强调色
- JetBrains Mono 等宽字体用于数据展示
- 极淡噪点纹理叠加背景
- 2px 小圆角，贴近工业硬朗质感

## 构建部署

```bash
# 前端生产构建
cd wms-web
npm run build        # 输出到 dist/

# 后端打包
cd wms-server
mvn clean package -DskipTests
```

## License

MIT
