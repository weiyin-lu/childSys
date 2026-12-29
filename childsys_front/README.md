# 儿童体适能中心管理系统 · 前端

基于 Vue 3、Vite 和 Element Plus 构建。请先按[项目启动说明](../README.md#快速启动)运行后端，再在本目录执行以下命令。

| 命令 | 用途 |
| --- | --- |
| `npm ci` | 根据锁文件安装依赖 |
| `npm run dev` | 启动开发服务器，默认地址为 [localhost:5173](http://localhost:5173/) |
| `npm run build` | 构建生产版本，输出到 `dist/` |
| `npm run preview` | 在本地预览构建结果 |

[请求配置](src/utils/request.js)默认指向 `http://localhost:8080`。如需调整后端地址，请同步检查该文件中的 `baseURL`。

## 源码导航

- [页面](src/views/)和[路由](src/router/)按业务模块组织。
- [接口封装](src/api/)负责调用后端服务。
- [状态管理](src/stores/)使用 Pinia。

本项目采用 [MIT-NC 非商业许可](../LICENSE)。
