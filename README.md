<p align="center"><img src="docs/mark.svg" width="88" height="88" alt="childSys"></p>
<h1 align="center">childSys · 儿童体适能中心管理系统</h1>
<p align="center">从会员建档、购买课时到预约签到，集中管理课程、场馆物资与运营数据。</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-0078D4" alt="Java 21">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.1.6-508326" alt="Spring Boot 3.1.6">
  <img src="https://img.shields.io/badge/Vue-3-00796b" alt="Vue 3">
  <img src="https://img.shields.io/badge/database-SQLite-003B57" alt="SQLite">
  <a href="LICENSE"><img src="docs/license.svg" alt="MIT-NC"></a>
</p>

<p align="center">
  <a href="https://github.com/weiyin-lu/childSys/archive/refs/heads/main.zip"><img src="https://img.shields.io/badge/%E4%B8%8B%E8%BD%BD%E6%BA%90%E7%A0%81-ZIP-00796b?style=for-the-badge&amp;logo=github" alt="下载 childSys 源码 ZIP"></a>
  <a href="#快速启动"><img src="https://img.shields.io/badge/%E5%BF%AB%E9%80%9F%E5%90%AF%E5%8A%A8-334155?style=for-the-badge" alt="快速启动"></a>
</p>
<p align="center">
  <a href="AGENTS.md">开发说明</a> ·
  <a href="#功能与角色">功能与角色</a> ·
  <a href="#技术栈">技术栈</a> ·
  <a href="#许可协议">许可协议</a>
</p>

## 功能与角色

| 模块 | 主要功能 |
| --- | --- |
| 会员管理 | 儿童档案、家长信息、课时购买与扣减、余额预警、会员状态管理 |
| 课程运营 | 课程分类、排课、预约报名、候补名单、签到 |
| 场馆物资 | 物资分类、出入库、库存预警、维修与报废审批、供应商管理 |
| 数据统计 | 仪表盘、会员统计、课程统计、物资统计 |

| 角色 | 职责 |
| --- | --- |
| 管理员 `ADMIN` | 管理所有模块和用户账号 |
| 工作人员 `STAFF` | 管理会员和物资，查看运营数据 |
| 教练 `COACH` | 管理课程与签到 |

## 快速启动

准备 JDK 21、Node.js（20.19 及以上的 20.x 版本，或 22.12 及以上版本）和 npm。打开两个终端，分别从仓库根目录执行以下命令。

### 1. 启动后端

在 Windows PowerShell 中运行：

```powershell
cd childSys
.\gradlew.bat bootRun
```

在 macOS 或 Linux 中运行：

```bash
cd childSys
sh gradlew bootRun
```

首次启动时，后端会在工作目录创建 SQLite 数据库 `childsys.db`，并执行[建表和数据初始化脚本](childSys/src/main/resources/db/)。无需单独启动数据库服务。

### 2. 启动前端

保持后端运行，在第二个终端执行：

```bash
cd childsys_front
npm ci
npm run dev
```

打开[管理页面](http://localhost:5173/)，或通过 [Swagger UI](http://localhost:8080/swagger-ui.html) 查看接口文档。若前端端口已被占用，请使用 Vite 在终端中显示的地址。

## 技术栈

| 组件 | 技术 |
| --- | --- |
| [后端](childSys/) | Java 21、Spring Boot 3.1.6、MyBatis-Plus 3.5.7、SQLite |
| [前端](childsys_front/) | Vue 3（组合式 API）、Vite、Element Plus、Pinia、Vue Router |
| 身份认证 | Spring Security、JWT |
| 接口文档 | SpringDoc OpenAPI、Swagger UI |
| 数据可视化 | ECharts、vue-echarts |
| 实时通知 | WebSocket |

## 许可协议

本项目采用 [MIT-NC 非商业许可](LICENSE)，仅限非商业用途。复制或分发本软件或其实质性部分时，须保留版权声明和完整许可文本。商业使用须另行取得版权人的书面许可。第三方组件沿用各自的许可协议。
