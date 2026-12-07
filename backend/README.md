# 高校考公备考一体化服务平台后端

技术：Java 17、Spring Boot 3.5、MyBatis-Plus、MySQL 8、Redis、JWT、Vue 3。

## 后端代码分层

```text
edu.campus.gongkao
├─ controller       HTTP 控制器：路由、参数绑定、统一响应
├─ service          业务服务接口
├─ service.impl     认证、用户、学习、管理、AI 业务实现
├─ mapper           MyBatis-Plus Mapper 与 JDBC 数据访问封装
├─ entity           数据库实体
├─ dto              请求参数对象
├─ vo               对外响应视图对象
├─ config            Spring Security、跨域等配置
├─ security          JWT 服务与认证过滤器
├─ cache             Redis 缓存
└─ common            统一响应、异常处理等公共组件
```

调用关系：`Controller → Service → ServiceImpl → Mapper → MySQL`；分类列表可经 `Redis` 缓存。AI 问答由 `AiService` 调用 OpenAI 兼容接口。

## 本机环境

- JDK 17：`D:\项目包和工具\OpenJDK17`
- Maven：`D:\项目包和工具\apache-maven-3.9.16`
- MySQL：本机 MySQL 8.0，默认监听 `127.0.0.1:3306`
- Redis：`D:\项目包和工具\Redis-x64-5.0.14.1`

在 IntelliJ IDEA 中直接运行后端时，需设置 `DB_PASSWORD` 环境变量，或在 `backend/config/application.properties` 写入本机的 `spring.datasource.password`。该本机配置已加入 `.gitignore`，请勿提交数据库密码。

数据库用户名为 `root`。密码从 `DB_PASSWORD` 环境变量读取；不要把真实密码写入仓库。初始化脚本会安全提示输入密码。

## 启动

1. 在 MySQL 8 中启动本地服务。
2. 在 `D:\毕设\backend` 启动 Redis：`powershell -ExecutionPolicy Bypass -File .\scripts\start-redis.ps1`。
3. 执行 `powershell -ExecutionPolicy Bypass -File .\scripts\run-backend.ps1`。默认 `local` 配置会创建缺失的 `campus_exam`，建表并补齐示例题目、试卷和资料。接口地址为 `http://localhost:8080`。
4. 在 `D:\毕设\frontend` 另开终端运行 `npm.cmd run dev`；Vite 会把 `/api` 转发至 `http://localhost:8080`。

在忽略提交的 `backend/config/application-local.properties` 中设置 `app.demo.user-password` 和 `app.demo.admin-password`，启动时会创建缺失的演示用户 `demo-user@example.test` 和管理员 `admin`。重复启动会保留已有账号密码。`prod` 配置下由部署流程管理数据库结构与账号。

需要手动初始化时，可运行 `scripts/init-db.ps1`。它会创建库、运行结构与迁移脚本并导入演示内容。单独执行 `db/schema.sql` 或迁移脚本时，先在 MySQL 客户端选择目标数据库。

需要补充题库演示数据时，可在 MySQL 客户端执行 `SOURCE D:/毕设/backend/src/main/resources/db/demo-questions.sql;`。脚本为“数量关系、资料分析、常识判断”各增加一题，重复执行不会重复插入。

Swagger UI：`http://localhost:8080/swagger-ui.html`；健康检查：`http://localhost:8080/api/health`。

## 认证

- `POST /api/auth/register`：`{ "email": "student@example.edu.cn", "password": "至少6位", "name": "同学" }`
- `POST /api/auth/login`：`{ "email": "student@example.edu.cn", "password": "...", "role": "STUDENT" }`；管理员选择管理员端时传 `"role": "ADMIN"`。所选身份必须与账号真实角色一致。
- 登录后将响应中的 token 放入 `Authorization: Bearer <token>`。
- 注册默认创建 `STUDENT` 用户和当日学习计划；`STUDENT` 对应用户端，`ADMIN` 对应管理员端。管理员角色只能由可信管理员在数据库配置，禁止通过注册接口自行指定。
- 管理员可以用账号 `admin` 登录。本机演示密码应在个人中心修改。正式环境设置 `SPRING_PROFILES_ACTIVE=prod`，并提供 `DB_PASSWORD` 和至少 32 字节的随机 `JWT_SECRET`。禁用用户或调整角色后，已有令牌的权限会在下一次请求时按数据库重新核对。
- 修改密码：`PUT /api/users/me/password`，提交 `oldPassword` 和 `newPassword`（至少 8 位）。
- 忘记密码：在 `/forgot-password` 选择用户端或管理员端，输入注册邮箱或管理员账号。`POST /api/auth/password-reset/request` 发送 6 位邮箱验证码；`POST /api/auth/password-reset/confirm` 提交账号、身份、验证码及新密码。验证码在 Redis 保存 10 分钟，60 秒内不能重复发送，最多尝试 5 次，使用成功后立即失效。密码修改后旧 JWT 会失效。
- 普通用户的验证码发送至注册邮箱。内置管理员账号 `admin` 不是邮箱，须先在管理员“账号设置”绑定找回邮箱；修改找回邮箱时需输入当前密码。
- 邮件发送需在本机环境配置 `MAIL_HOST`、`MAIL_PORT`、`MAIL_USERNAME`、`MAIL_PASSWORD` 和可选的 `MAIL_FROM`、`MAIL_SSL`、`MAIL_STARTTLS`。例如 QQ 邮箱使用 SMTP 授权码作为 `MAIL_PASSWORD`，不要填写网页登录密码。未配置邮件服务时，发送接口返回 503，不会在响应或日志中泄露验证码。
- 本机答辩演示需创建管理员时，先通过注册页创建账号，再由数据库管理员在 `campus_exam` 中执行 `UPDATE sys_user SET role='ADMIN' WHERE email='管理员邮箱';`。请只对你控制的演示账号操作。
- 从旧三端版本升级时，执行 `src/main/resources/db/migration-20261118-two-roles.sql`，将原 `TEACHER` 账号转为 `STUDENT` 并保留数据；重新运行 `scripts/init-db.ps1` 也会执行该迁移。迁移前旧教师账号无法访问业务接口。
- 已有数据库还需执行 `src/main/resources/db/migration-20261118-password-reset.sql`，新增管理员找回邮箱和令牌版本字段；`scripts/init-db.ps1` 已包含这一步，重复运行安全。

## 主要接口

已有数据库升级通知功能时，执行 `src/main/resources/db/migration-20261114-notices.sql`。新数据库执行完整的 `schema.sql`。通知使用 `GET /api/notices`、`POST /api/notices/{id}/read` 和管理员 `POST /api/admin/notices`。管理端还提供题目批量 JSON 导入、资料文件上传及发布状态管理；上传文件默认保存在 `backend/uploads`，可用 `UPLOAD_DIR` 调整位置。

试卷流程：先调用 `POST /api/practice/papers/{id}/start` 获取会话，再用 `POST /api/practice/answer` 逐题提交；试卷模式提交时不返回标准答案。交卷调用 `POST /api/practice/sessions/{id}/finish`，返回成绩与解析。服务端按题卷时长限制提交，重复提交同一道题会拒绝。`GET /api/practice/sessions` 返回个人最近练习记录。
考试期间可以查看全卷、按题号跳转和回看已提交选项。未交卷时，`GET /api/practice/papers/active` 返回最近一场会话和已提交的选项，用于恢复作答进度及剩余时间。开始新试卷时，上一场未交卷会话自动结束。

批量导入使用 `POST /api/admin/questions/batch`，请求体为最多 100 个题目对象的 JSON 数组；字段包括 `categoryId`、`stem`、`optionA` 至 `optionD`、`answer`、`explanation`、`status`。资料文件通过 `POST /api/admin/resources/upload` 上传，大小上限 20 MB；获取文件需登录，上传仅限管理员。
交流区的新帖子进入 `PENDING` 状态，管理员在内容审核页通过后才会公开。

`/api/users/me`、`/api/questions`、`/api/questions/categories`、`/api/practice/answer`、`/api/plans`、`/api/plans/today`、`/api/reports/summary`、`/api/papers`、`/api/resources`、`/api/community/posts`、`/api/admin/**`、`/api/ai/chat`。

用户端已接通的流程：题库或题卷练习提交答案、查看解析与报告；新建或完成计划任务；收藏题目和资料；发布社区问题及回复。`GET /api/papers/{id}/questions` 只返回题干和选项，答案与解析仅在提交后返回。资料没有 `fileUrl` 时，前端显示待上传状态。

初始化脚本提供平台原创演示卷。额外导入的国考、江苏省考回忆整理卷带版本标记，参考答案取自第三方题库。题目来源记录在 `question.source`，本机配图在 `frontend/public/paper-assets`，该目录不纳入 Git。用于本机学习研究的回忆整理卷不会随新库初始化导入，可查阅[来源及版权说明](https://github.com/ProfessorZhi/gwy-zhenti#版权与免责声明)。

AI 接口采用 OpenAI 兼容 `POST {AI_BASE_URL}/chat/completions` 格式，需配置 `AI_BASE_URL`、`AI_API_KEY`、`AI_MODEL`。未配置时服务仍正常启动，问答接口会返回 503 中文提示。AI 密钥和数据库密码不应提交。

演示题为平台自建示例，不能替代真实授权题库。应用代码未包含学校 SSO、短信发送或商业 AI 密钥。
