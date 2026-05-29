# 羽毛球馆预约管理系统 - 项目结构

## 目录结构

```
ball/
├── src/                              # Spring Boot 后端源码
│   ├── main/
│   │   ├── java/com/itheima/ball/
│   │   │   ├── BallApplication.java  # 应用启动类
│   │   │   │
│   │   │   ├── common/               # 公共组件
│   │   │   │   ├── ApiResponse.java  # 统一响应封装
│   │   │   │   └── Constants.java    # 常量定义
│   │   │   │
│   │   │   ├── config/               # 配置类
│   │   │   │   ├── CacheConfig.java          # 缓存配置
│   │   │   │   ├── CorsConfig.java           # 跨域配置
│   │   │   │   ├── DataInitializer.java      # 数据初始化
│   │   │   │   ├── OpenApiConfig.java        # Swagger配置
│   │   │   │   ├── SecurityConfig.java       # 安全配置
│   │   │   │   └── WebMvcConfig.java         # Web MVC配置
│   │   │   │
│   │   │   ├── controller/            # 控制器层
│   │   │   │   ├── ApiController.java          # 通用API基类
│   │   │   │   ├── CoachApiController.java     # 教练API（用户端）
│   │   │   │   ├── HealthController.java        # 健康检查
│   │   │   │   ├── PageController.java          # 页面控制器
│   │   │   │   ├── StringingApiController.java  # 穿线API（用户端）
│   │   │   │   ├── UserApiController.java      # 用户API
│   │   │   │   ├── UserController.java          # 用户控制器
│   │   │   │   ├── AdminCoachApiController.java    # 教练管理API（管理端）
│   │   │   │   └── AdminStringingApiController.java # 穿线管理API（管理端）
│   │   │   │
│   │   │   ├── dto/                     # 数据传输对象
│   │   │   │   ├── BookingDTO.java      # 预约DTO
│   │   │   │   ├── PageDTO.java         # 分页DTO
│   │   │   │   └── UserDTO.java         # 用户DTO
│   │   │   │
│   │   │   ├── entity/                  # 实体类（JPA）
│   │   │   │   ├── Admin.java           # 管理员
│   │   │   │   ├── Booking.java         # 预约记录
│   │   │   │   ├── Coach.java           # 教练
│   │   │   │   ├── Court.java           # 场地
│   │   │   │   ├── MemberUpgradeRecord.java  # 会员升级记录
│   │   │   │   ├── StringingConfig.java # 穿线配置
│   │   │   │   ├── StringingOrder.java  # 穿线订单
│   │   │   │   ├── StringMaterial.java  # 线材
│   │   │   │   └── User.java            # 用户
│   │   │   │
│   │   │   ├── repository/             # 数据访问层（JPA）
│   │   │   │   ├── AdminRepository.java
│   │   │   │   ├── BookingRepository.java
│   │   │   │   ├── CoachRepository.java
│   │   │   │   ├── CourtRepository.java
│   │   │   │   ├── MemberUpgradeRecordRepository.java
│   │   │   │   ├── StringingConfigRepository.java
│   │   │   │   ├── StringingOrderRepository.java
│   │   │   │   ├── StringMaterialRepository.java
│   │   │   │   └── UserRepository.java
│   │   │   │
│   │   │   ├── service/                # 业务逻辑层
│   │   │   │   ├── AdminService.java
│   │   │   │   ├── BookingService.java
│   │   │   │   ├── CoachService.java
│   │   │   │   ├── CourtService.java
│   │   │   │   ├── StringingConfigService.java
│   │   │   │   ├── StringingOrderService.java
│   │   │   │   ├── StringMaterialService.java
│   │   │   │   └── UserService.java
│   │   │   │
│   │   │   ├── exception/              # 异常处理
│   │   │   │   ├── BusinessException.java
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   │
│   │   │   ├── interceptor/            # 拦截器
│   │   │   │   └── LoginInterceptor.java
│   │   │   │
│   │   │   ├── util/                   # 工具类
│   │   │   │
│   │   │   └── dto/                    # (重复定义，可能需要清理)
│   │   │
│   │   └── resources/
│   │       ├── application.properties   # 主配置
│   │       ├── application-dev.properties   # 开发环境配置
│   │       ├── application-prod.properties  # 生产环境配置
│   │       ├── logback.xml             # 日志配置
│   │       ├── static/                 # 静态资源
│   │       │   ├── css/
│   │       │   └── js/
│   │       └── templates/              # Thymeleaf模板
│   │           ├── index.html          # 首页
│   │           ├── login.html          # 登录页
│   │           ├── booking.html        # 预约页
│   │           ├── court.html         # 场地页
│   │           ├── users.html         # 用户管理页
│   │           ├── coaches-admin.html  # 教练管理页
│   │           └── stringing-admin.html # 穿线管理页
│   │
│   └── test/                           # 测试代码
│
├── user-frontend/                      # Vue 3 前端
│   ├── src/
│   │   ├── api/                        # API接口封装
│   │   │   ├── booking.js              # 预约相关API
│   │   │   ├── coach.js                # 教练相关API
│   │   │   ├── stringing.js            # 穿线相关API
│   │   │   └── user.js                 # 用户相关API
│   │   │
│   │   ├── assets/                     # 静态资源
│   │   │
│   │   ├── components/                 # 公共组件
│   │   │   └── Footer.vue              # 页脚组件
│   │   │
│   │   ├── router/                     # 路由配置
│   │   │
│   │   ├── store/                      # Pinia状态管理
│   │   │   └── user.js                 # 用户状态
│   │   │
│   │   ├── utils/                      # 工具函数
│   │   │
│   │   ├── views/                      # 页面视图
│   │   │   ├── Home.vue                # 首页
│   │   │   ├── Layout.vue              # 布局
│   │   │   ├── Login.vue               # 登录
│   │   │   ├── Register.vue            # 注册
│   │   │   ├── Booking.vue             # 预约页面
│   │   │   ├── MyBookings.vue          # 我的预约
│   │   │   ├── Profile.vue             # 个人资料
│   │   │   │
│   │   │   ├── coach/                  # 教练相关页面
│   │   │   │   ├── CoachCard.vue
│   │   │   │   ├── CoachList.vue
│   │   │   │   ├── CoachModal.vue
│   │   │   │   └── RadarChart.vue
│   │   │   │
│   │   │   └── stringing/              # 穿线相关页面
│   │   │       ├── StringingHome.vue
│   │   │       ├── StringingOrder.vue
│   │   │       ├── StringingOrderDetail.vue
│   │   │       └── MyStringingOrders.vue
│   │   │
│   │   ├── App.vue                     # 根组件
│   │   └── main.js                     # 入口文件
│   │
│   ├── index.html                      # HTML入口
│   ├── package.json                    # 依赖配置
│   ├── vite.config.js                  # Vite配置
│   ├── tailwind.config.js              # Tailwind配置
│   └── postcss.config.js               # PostCSS配置
│
├── database.sql                        # 数据库初始化脚本
├── pom.xml                             # Maven配置
├── mvnw, mvnw.cmd                      # Maven Wrapper
├── .gitignore
└── .gitattributes
```

## 模块说明

### 后端模块（Spring Boot 3.3.4）

| 模块 | 说明 |
|------|------|
| controller | 提供 RESTful API 接口 |
| service | 业务逻辑层 |
| repository | 数据访问层（JPA） |
| entity | 数据库实体类 |
| dto | 数据传输对象 |
| config | 配置类（安全、跨域、缓存等） |
| exception | 全局异常处理 |

### 前端模块（Vue 3 + Element Plus）

| 模块 | 说明 |
|------|------|
| api | API 接口封装（axios） |
| views | 页面组件 |
| components | 公共组件 |
| store | Pinia 状态管理 |
| router | Vue Router 路由 |
| utils | 工具函数 |

## 技术栈

### 后端
- Spring Boot 3.3.4
- Spring Data JPA
- Spring Security
- MySQL 8.0+
- Lombok
- springdoc-openapi (Swagger)

### 前端
- Vue 3.4
- Vite 7
- Element Plus 2.6
- Vue Router 4
- Pinia 2.1
- Tailwind CSS 3.4
- Axios

## 快速启动

### 一键启动（推荐）
```bash
# 双击运行
start.bat
```

### 手动启动

#### 1. 初始化数据库
确保 MySQL 服务运行中，root 密码为 `123456`

#### 2. 启动后端
```bash
mvnw.cmd spring-boot:run
```

#### 3. 启动前端（新终端）
```bash
cd user-frontend
npm install    # 首次运行需要
npm run dev
```

### 访问地址

| 服务 | 地址 |
|------|------|
| 前端 | http://localhost:3000 |
| 后端 API | http://localhost:8081 |
| Swagger 文档 | http://localhost:8081/swagger-ui.html |

### 默认账号
- 用户名：`admin`
- 密码：`123456`

## 数据库配置

- 类型：MySQL 8.0+
- 数据库名：`ball_court`
- 用户名：`root`
- 密码：`123456`
- 端口：`3306`
