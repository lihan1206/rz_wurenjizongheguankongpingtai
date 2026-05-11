# 无人机综合管控平台

## 技术栈
- 前端：Vue 3 + Vite + Element Plus
- 后端：Spring Boot + MyBatis + Spring Security + JWT
- 数据库：MySQL 8.0
- 部署：Docker + Nginx

## 启动方式
1. 确保已安装 Docker Desktop。
2. 在项目根目录执行：
   ```bash
   docker compose up --build
   ```
3. 打开：
- 前端：http://localhost:13000
- 后端：http://localhost:18080
- 数据库：localhost:13306

## 测试账号
- 用户名：`admin`
- 密码：`123456`

## 说明
- 所有数据均来自真实 MySQL，不使用 Mock。
- 删除操作统一使用页面内的 UI 弹窗确认。
- 所有文案均使用中文。
