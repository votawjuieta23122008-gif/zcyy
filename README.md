# 面向高校的考公备考一体化服务平台

毕业设计项目，采用 Vue 3 前端与 Spring Boot 后端分离架构，提供用户端和管理员端。数据存储使用 MySQL，缓存与找回密码验证码使用 Redis，身份认证使用 JWT。

## 目录

- `frontend/`：Vue 3 + Vite 页面与前端测试，使用说明见 [frontend/README.md](frontend/README.md)。
- `backend/`：Spring Boot 接口、数据库脚本与后端测试，使用说明见 [backend/README.md](backend/README.md)。
- `docs/`：项目设计文档。
- `scripts/`：本机辅助脚本。

## 本地启动

1. 启动 MySQL，并按 [后端说明](backend/README.md)配置本机数据库账号。后端首次以本地配置启动时会创建 `campus_exam` 并初始化演示数据。
2. 启动 Redis 和后端，后端默认使用 `http://localhost:8080`。
3. 进入 `frontend/`，执行 `npm.cmd run dev`，在浏览器访问 `http://localhost:5173`。

找回密码需要配置 SMTP，管理员还须先在账号设置中绑定找回邮箱。环境变量示例见 `backend/.env.example`，本机真实密码与密钥不应提交到仓库。
