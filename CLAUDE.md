# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

儿童体适能中心管理系统。后端 Java/Spring Boot，前端 Vue 3/Vite。

## 常用命令

```bash
# 后端 (端口 8080)
cd childSys && ./gradlew bootRun      # 启动
cd childSys && ./gradlew test         # 测试

# 前端 (API 请求指向 localhost:8080)
cd childsys_front && npm run dev      # 启动开发服务器
cd childsys_front && npm run build    # 生产构建
```

全栈开发需同时启动后端和前端。

## 技术栈

- **后端**: Java 21, Spring Boot 3.1.6 (Web/Security/AOP/WebSocket), MyBatis-Plus 3.5.7, SQLite, JWT (jjwt), SpringDoc OpenAPI, PDFBox
- **前端**: Vue 3 (Composition API), Vite, Element Plus, Pinia, Vue Router, ECharts, Axios, WebSocket (自动重连)

## 后端分层结构

```
controller/   -- REST接口，通过 @RequireLogin / @RequireRole 控制权限
service/      -- 业务接口
service/impl/ -- 业务实现
mapper/       -- MyBatis-Plus BaseMapper
entity/       -- 数据库实体
dto/          -- 数据传输对象
common/       -- Result<T>, UserContext (ThreadLocal), 注解, 常量
config/       -- Security, JWT拦截器, AuthAspect, WebSocket, CORS, 数据库初始化
```

## 认证与权限

1. `JwtAuthInterceptor` 从 `Authorization: Bearer <token>` 中解析 JWT，设置 `UserContext`（ThreadLocal）
2. `AuthAspect` 拦截 `@RequireLogin` / `@RequireRole("ADMIN")` 注解，校验登录和角色
3. 三种角色：`ADMIN`、`STAFF`、`COACH`。ADMIN 拥有全部权限
4. `/api/auth/login` 排除在 JWT 拦截之外

## 前端路由

除 `/login` 外，所有页面都是 Layout 的子路由（侧边栏导航），均使用懒加载。主要模块：`/dashboard` 首页统计、`/member/*` 会员/课时/家长、`/course/*` 课程/排课/预约、`/material/*` 物资/库存/维修、`/user` 账号管理、`/supplier` 供应商。

## API 响应格式

所有接口返回 `Result<T>`：`{ code: 200, message, data, timestamp }`。前端 Axios 拦截器对 `code !== 200` 弹出 `ElMessage.error`；401 时清除登录态跳转 `/login`。

## 数据库

SQLite 单文件 `childsys.db`。首次启动时 `DatabaseInitializer` 自动执行 `db/schema.sql` 和 `db/data.sql` 建表导数据。ID 使用雪花算法（`assign_id`）。所有表逻辑删除（`deleted = 0`）。
