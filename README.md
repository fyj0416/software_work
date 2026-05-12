# 实验室设备管理系统

一个基于 Spring Boot + Vue 3 的全栈实验室设备管理系统。

## 技术栈

### 后端
- Spring Boot 2.7.18
- MyBatis Plus 3.5.5
- MySQL 8.0
- JWT 认证
- EasyExcel

### 前端
- Vue 3
- Element Plus
- Vue Router
- Pinia
- Axios
- ECharts

## 功能特性

- 用户管理（管理员、教师、学生三种角色）
- 设备信息管理（增删改查、导入导出）
- 设备借用归还流程（申请、审核、归还）
- 设备预约功能
- 维护维修记录管理
- 数据统计与可视化
- 权限控制

## 快速开始

### 1. 数据库初始化

```bash
# 登录 MySQL
mysql -u root -p

# 执行初始化脚本
source database/init.sql
```

### 2. 后端启动

```bash
cd backend

# 修改 src/main/resources/application.yml 中的数据库配置
# 修改 username 和 password 为你的 MySQL 账号密码

# 使用 Maven 启动
mvn spring-boot:run

# 或者使用 IDE 直接运行 LabEquipmentApplication.java
```

后端将在 http://localhost:8080 启动

### 3. 前端启动

```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端将在 http://localhost:3000 启动

## 默认账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | 123456 | 管理员 |
| teacher1 | 123456 | 教师 |
| teacher2 | 123456 | 教师 |
| student1 | 123456 | 学生 |
| student2 | 123456 | 学生 |

## 项目结构

```
lab-equipment-system/
├── backend/                    # Spring Boot 后端
│   ├── src/main/java/com/lab/equipment/
│   │   ├── LabEquipmentApplication.java
│   │   ├── entity/            # 实体类
│   │   ├── mapper/            # MyBatis Mapper
│   │   ├── service/           # 服务层
│   │   ├── controller/        # 控制器
│   │   ├── config/            # 配置类
│   │   ├── common/            # 通用类
│   │   ├── util/              # 工具类
│   │   └── interceptor/       # 拦截器
│   ├── src/main/resources/
│   │   └── application.yml
│   └── pom.xml
├── frontend/                   # Vue 3 前端
│   ├── src/
│   │   ├── api/               # API 接口
│   │   ├── views/             # 页面组件
│   │   ├── router/            # 路由配置
│   │   ├── store/             # 状态管理
│   │   ├── utils/             # 工具函数
│   │   ├── App.vue
│   │   └── main.js
│   ├── package.json
│   └── vite.config.js
└── database/
    └── init.sql               # 数据库初始化脚本
```

## 主要功能模块

### 管理员功能
- 设备管理（增删改查、导入导出）
- 借用审核（同意/拒绝借用申请）
- 借用归还管理
- 维护维修记录管理
- 用户管理
- 数据统计与报表

### 教师/学生功能
- 设备查询
- 设备借用申请
- 设备预约
- 查看个人借用/预约记录

## API 接口

### 认证接口
- POST `/api/auth/login` - 用户登录
- POST `/api/auth/register` - 用户注册

### 设备接口
- GET `/api/devices` - 获取设备列表
- POST `/api/devices` - 添加设备
- PUT `/api/devices/{id}` - 更新设备
- DELETE `/api/devices/{id}` - 删除设备
- GET `/api/devices/export` - 导出设备
- POST `/api/devices/import` - 导入设备

### 借用接口
- POST `/api/borrow/apply` - 申请借用
- POST `/api/borrow/{id}/approve` - 审核通过
- POST `/api/borrow/{id}/reject` - 审核拒绝
- POST `/api/borrow/{id}/return` - 归还设备
- GET `/api/borrow/pending` - 获取待审核列表

### 预约接口
- POST `/api/reservations` - 创建预约
- POST `/api/reservations/{id}/cancel` - 取消预约
- GET `/api/reservations/my-reservations` - 我的预约

## 注意事项

1. 确保 MySQL 8.0 已安装并运行
2. 确保 JDK 17 已安装
3. 确保 Node.js 16+ 已安装
4. 首次运行需要执行数据库初始化脚本
5. 修改后端配置文件中的数据库连接信息

## 开发说明

- 后端端口：8080
- 前端端口：3000
- 前端开发时通过 Vite 代理访问后端 API
- JWT Token 有效期：24小时
- 密码使用 BCrypt 加密存储

## 许可证

MIT License
