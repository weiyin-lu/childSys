# 儿童体适能中心管理系统

基于 Spring Boot + Vue 3 的儿童体适能中心管理平台，涵盖会员管理、课程运营、场馆物资和统计分析四大核心模块。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Java 21, Spring Boot 3.1.6, MyBatis-Plus 3.5, SQLite |
| 前端 | Vue 3 (Composition API), Vite, Element Plus, Pinia |
| 认证 | Spring Security + JWT |
| 文档 | SpringDoc OpenAPI (Swagger) |
| 图表 | ECharts (vue-echarts) |
| 实时通知 | WebSocket |

## 快速启动

```bash
# 后端 (端口 8080)
cd childSys
./gradlew bootRun

# 前端 (端口 5173)
cd childsys_front
npm install
npm run dev
```

启动后访问：前端 `http://localhost:5173`，接口文档 `http://localhost:8080/swagger-ui.html`

## 模块功能

- **会员管理** — 儿童档案、家长信息、课时购买/消耗、余额预警、状态管理
- **课程运营** — 课程分类与排课、预约报名、候补名单、签到管理
- **场馆物资** — 物资分类、出入库、库存预警、维修报废审批、供应商管理
- **数据统计** — 仪表盘图表、会员/课程/物资统计

## 系统角色

| 角色 | 权限 |
|------|------|
| ADMIN | 全部权限，可管理用户账号 |
| STAFF | 会员管理、物资管理、数据查看 |
| COACH | 课程管理、签到管理 |
