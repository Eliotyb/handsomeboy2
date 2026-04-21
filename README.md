# 🏫 KindiCare - 若依幼儿园管理系统

<div align="center">

![License](https://img.shields.io/badge/license-MIT-green.svg)
![Vue](https://img.shields.io/badge/Vue-3.x-4FC08D?logo=vue.js)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.18-6DB33F?logo=spring-boot)
![Element Plus](https://img.shields.io/badge/Element%20Plus-2.x-409EFF?logo=element)
![MySQL](https://img.shields.io/badge/MySQL-8.0+-4479A1?logo=mysql)

**一款现代化的幼儿园管理系统，助力智慧教育！** 🎉

[功能特性](#-功能特性) · [快速开始](#-快速开始) · [技术架构](#-技术架构) · [系统预览](#-系统预览) · [部署指南](#-部署指南)

</div>

---

## ✨ 项目简介

**KindiCare（若依幼儿园）** 是一套功能完善、界面美观的幼儿园管理系统，专为幼儿园、早教机构设计。系统采用前后端分离架构，支持 PC 端和移动端访问，提供学生管理、消息通知、班级动态、考勤统计等全方位功能。

### 🎯 核心价值

- 📱 **多端适配**：完美支持电脑端和手机端，随时随地管理
- 🔐 **安全可靠**：JWT + Redis 双重认证，数据安全有保障
- 🎨 **界面精美**：现代化 UI 设计，操作简单直观
- ⚡ **响应迅速**：基于 Vue3 + Vite 构建，体验流畅
- 🔧 **易于部署**：一键启动，开箱即用

---

## 📋 功能特性

### 👨‍🎓 学生管理
- ✅ 学生档案 CRUD 操作
- ✅ 班级分配与管理
- ✅ 家长信息关联
- ✅ 学号自动生成
- ✅ 批量导入/导出
- ✅ 学生状态跟踪（在园/请假/离园）

### 💬 消息中心
- ✅ 多类型消息支持（系统/私信/公告/健康）
- ✅ 消息已读/未读状态
- ✅ 消息收藏与标记
- ✅ 实时通知推送
- ✅ 消息搜索与筛选

### 🌟 班级圈动态
- ✅ 发布班级精彩瞬间
- ✅ 图片多图上传
- ✅ 点赞与评论互动
- ✅ 动态分类浏览
- ✅ 收藏与分享功能

### 📊 数据仪表盘
- ✅ 园所概况实时统计
- ✅ 在园人数与出勤率
- ✅ 教师人员统计
- ✅ 待办事项提醒
- ✅ 数据可视化图表

### 👤 个人中心
- ✅ 个人资料编辑
- ✅ 头像上传更换
- ✅ 密码修改
- ✅ 登录设备管理
- ✅ 使用统计数据

### ⚙️ 系统设置
- ✅ 主题切换（4种配色）
- ✅ 语言设置
- ✅ 通知与声音控制
- ✅ 字体大小调整
- ✅ 缓存清理与数据导出

### 🔐 安全认证
- ✅ 图形验证码防刷
- ✅ JWT Token 认证
- ✅ Redis 会话存储
- ✅ BCrypt 密码加密
- ✅ 角色权限管理（管理员/教师/家长）

---

## 🛠️ 技术架构

### 前端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| **Vue.js** | 3.x | 渐进式 JavaScript 框架 |
| **Vite** | 5.x | 新一代前端构建工具 |
| **Element Plus** | 2.x | 基于 Vue 3 的 UI 组件库 |
| **Vue Router** | 4.x | 官方路由管理器 |
| **Pinia** | 2.x | Vue 状态管理库 |
| **Axios** | 1.x | HTTP 客户端 |

### 后端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| **Spring Boot** | 2.7.18 | Java 应用框架 |
| **MyBatis Plus** | 3.5.3 | ORM 框架 |
| **MySQL** | 8.0+ | 关系型数据库 |
| **Redis** | 6.x | 缓存与会话存储 |
| **JWT (jjwt)** | 0.9.1 | JSON Web Token |
| **Hutool** | 5.8.16 | Java 工具类库 |
| **Lombok** | - | 简化 Java 代码 |

---

## 🖼️ 系统预览

### 📱 登录页面
- 支持账号密码登录、微信扫码、短信验证码三种方式
- 图形验证码防护
- 响应式布局，手机端完美适配

### 📊 仪表盘首页
- 园所核心数据一目了然
- 常用功能快捷入口
- 待办事项实时提醒

### 👨‍🎓 学生管理
- 卡片式学生列表展示
- 强大的搜索与筛选功能
- 便捷的新增/编辑操作

### 💬 消息中心
- 分类消息列表
- 已读/未读状态标识
- 批量操作支持

### 🌟 班级圈
- 社交化动态展示
- 图文混排发布
- 点赞评论互动

### ⚙️ 个人中心 & 设置
- 完善的个人资料管理
- 丰富的系统配置选项
- 多主题切换支持

> 📸 更多截图请查看项目 `若依幼儿园ui界面/` 目录

---

## 🚀 快速开始

### 📦 环境要求

- **Node.js** >= 16.0.0
- **Java** >= 1.8
- **Maven** >= 3.6.0
- **MySQL** >= 8.0
- **Redis** >= 6.0

### 🗄️ 数据库初始化

```bash
# 1. 创建数据库
mysql -u root -p < backend/src/main/resources/db/init.sql

# 数据库将自动创建以下表：
# - sys_user: 用户信息表
# - sys_student: 学生信息表
# - sys_message: 消息表
# - sys_moment: 班级圈动态表
```

### 🔧 配置文件

编辑 `backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/kindergarten_db
    username: root          # 你的数据库用户名
    password: 123456       # 你的数据库密码
  redis:
    host: localhost        # Redis 地址
    port: 6379            # Redis 端口
    password:             # Redis 密码（如有）
```

### ▶️ 启动后端服务

```bash
cd backend

# 方式一：使用 Maven 直接运行
mvn spring-boot:run

# 方式二：打包后运行
mvn clean package -DskipTests
java -jar target/kindergarten-backend-1.0.0.jar
```

后端服务将在 **http://localhost:8081** 启动

### 🎨 启动前端服务

```bash
cd frontend

# 安装依赖（首次运行）
npm install

# 启动开发服务器
npm run dev
```

前端服务将在 **http://localhost:3000** 启动

### 🔑 默认账号

| 角色 | 用户名 | 密码 | 权限 |
|------|--------|------|------|
| **管理员** | admin | admin123 | 全部权限 |
| **教师** | teacher01 | admin123 | 教学/学生/消息 |
| **家长** | parent01 | admin123 | 查看/消息/动态 |

---

## 📁 项目结构

```
kindergarten/
├── backend/                          # 后端项目
│   ├── src/main/java/com/kindergarten/
│   │   ├── KindergartenApplication.java   # 启动类
│   │   ├── config/                        # 配置类
│   │   │   └── CorsConfig.java            # 跨域配置
│   │   ├── controller/                    # 控制器层
│   │   │   ├── AuthController.java        # 认证控制器
│   │   │   ├── DashboardController.java   # 仪表盘控制器
│   │   │   ├── StudentController.java     # 学生控制器
│   │   │   ├── MessageController.java     # 消息控制器
│   │   │   └── MomentController.java      # 动态控制器
│   │   ├── service/                       # 服务层
│   │   │   ├── impl/                      # 服务实现
│   │   │   └── IUserService.java           # 服务接口
│   │   ├── mapper/                        # 数据访问层
│   │   ├── domain/                        # 实体类
│   │   │   └── SysUser.java               # 用户实体
│   │   ├── entity/                        # 业务实体
│   │   │   ├── Student.java               # 学生实体
│   │   │   ├── Message.java               # 消息实体
│   │   │   └── Moment.java                # 动态实体
│   │   └── common/                        # 公共模块
│   │       ├── core/domain/               # 统一响应
│   │       │   └── AjaxResult.java         # 响应结果封装
│   │       └── utils/                     # 工具类
│   │           └── CaptchaUtils.java       # 验证码工具
│   └── src/main/resources/
│       ├── application.yml                # 应用配置
│       └── db/
│           └── init.sql                    # 数据库初始化脚本
│   └── pom.xml                            # Maven 配置
│
├── frontend/                         # 前端项目
│   ├── src/
│   │   ├── views/                        # 页面组件
│   │   │   ├── Login.vue                 # 登录页
│   │   │   ├── Dashboard.vue             # 仪表盘
│   │   │   ├── Students.vue              # 学生管理
│   │   │   ├── Messages.vue              # 消息中心
│   │   │   ├── Moments.vue               # 班级圈
│   │   │   ├── Profile.vue               # 个人中心
│   │   │   └── Settings.vue              # 系统设置
│   │   ├── api/
│   │   │   └── request.js                # API 请求封装
│   │   ├── router/
│   │   │   └── index.js                  # 路由配置
│   │   ├── store/
│   │   │   └── auth.js                   # 认证状态管理
│   │   ├── App.vue                       # 根组件
│   │   └── main.js                       # 入口文件
│   ├── index.html                         # HTML 模板
│   ├── vite.config.js                     # Vite 配置
│   └── package.json                       # 依赖配置
│
├── 若依幼儿园ui界面/                     # UI 设计参考图
├── pages/                               # 其他页面资源
└── README.md                            # 项目文档
```

---

## 📡 API 接口文档

### 认证相关

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | `/api/auth/captcha` | 获取验证码 | ❌ |
| POST | `/api/auth/login` | 用户登录 | ❌ |
| POST | `/api/auth/register` | 用户注册 | ❌ |
| POST | `/api/auth/logout` | 退出登录 | ✅ |
| GET | `/api/auth/verify-token` | 验证 Token | ✅ |

### 业务接口

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | `/api/dashboard/stats` | 获取统计数据 | ✅ |
| GET | `/api/students/list` | 学生列表 | ✅ |
| POST | `/api/students/add` | 新增学生 | ✅ |
| PUT | `/api/students/edit` | 编辑学生 | ✅ |
| DELETE | `/api/students/delete` | 删除学生 | ✅ |
| GET | `/api/messages/list` | 消息列表 | ✅ |
| POST | `/api/messages/send` | 发送消息 | ✅ |
| GET | `/api/moments/list` | 动态列表 | ✅ |
| POST | `/api/moments/publish` | 发布动态 | ✅ |

> 📝 详细接口文档可在启动后通过 Swagger 访问（如已集成）

---

## 🌐 部署指南

### Docker 部署（推荐）

```bash
# 构建并启动所有服务
docker-compose up -d

# 查看日志
docker-compose logs -f
```

### 生产环境部署

1. **前端构建**
```bash
cd frontend
npm run build
# 将 dist/ 目录部署到 Nginx
```

2. **后端部署**
```bash
cd backend
mvn clean package -DskipTests
# 将 jar 包部署到服务器，配合 Nginx 反向代理
```

3. **Nginx 配置示例**
```nginx
server {
    listen 80;
    server_name your-domain.com;

    location / {
        root /path/to/dist;
        try_files $uri $uri/ /index.html;
    }

    location /api {
        proxy_pass http://localhost:8081;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

---

## 🤝 贡献指南

欢迎提交 Issue 和 Pull Request！

### 开发流程

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 提交 Pull Request

### 代码规范

- 遵循 ESLint/Prettier 代码风格
- 提交信息使用 Conventional Commits 规范
- 确保 TypeScript/JavaScript 类型正确
- 编写必要的注释

---

## 📜 更新日志

### v1.0.0 (2024-04-21)

#### ✨ 新功能
- ✅ 用户认证系统（登录/注册/JWT）
- ✅ 图形验证码生成与校验
- ✅ 学生档案管理（CRUD）
- ✅ 消息通知系统
- ✅ 班级动态发布
- ✅ 数据仪表盘
- ✅ 个人中心
- ✅ 系统设置（主题/语言等）
- ✅ 手机端响应式适配

#### 🐛 修复
- 修复验证码生成逻辑问题
- 修复前端响应解析错误
- 优化 localStorage 异常处理

---

## 📄 许可证

本项目采用 [MIT License](LICENSE) 开源协议。

```
MIT License

Copyright (c) 2024 KindiCare Team

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.
```

---

## 🙏 致谢

- [Vue.js](https://vuejs.org/) - 渐进式 JavaScript 框架
- [Element Plus](https://element-plus.org/) - Vue 3 UI 组件库
- [Spring Boot](https://spring.io/projects/spring-boot) - Java 应用框架
- [MyBatis Plus](https://baomidou.com/) - MyBatis 增强工具包
- [Hutool](https://www.hutool.cn/) - Java 工具集

---

## 📞 联系我们

- 📧 Email: support@kindicare.com
- 💬 Issues: [GitHub Issues](https://github.com/your-repo/kindergarten/issues)
- 📱 Website: https://kindicare.com

---

<div align="center">

**⭐ 如果这个项目对你有帮助，请给一个 Star 支持一下！⭐**

Made with ❤️ by KindiCare Team

</div>
