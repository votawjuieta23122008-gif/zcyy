# 前端项目

Vue 3 + Vite 前端页面均位于本目录。`src/components` 存放登录、个人中心、用户端各页面及管理员工作台组件。平台只有用户端与管理员端两个入口。

在 PowerShell 中启动：

```powershell
cd D:\毕设\frontend
npm.cmd run dev
```

默认访问 `http://localhost:5173`。

仓库内另有快捷命令 `frontend-dev`（对应 `scripts/frontend-dev.cmd`，已在用户 PATH 中），可在任意目录直接启动，参数会透传给 Vite，例如 `frontend-dev --port 5180`。

前端 `/api` 请求由 Vite 转发到 `http://localhost:8080`，因此请先启动后端。
登录页的“忘记密码？”进入 `/forgot-password`，通过邮箱验证码修改密码。实际发信需要后端配置 SMTP；管理员需先在账号设置绑定找回邮箱。

构建与检查：

```powershell
npm.cmd run build
npm.cmd test
```
