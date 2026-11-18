# 高校公考平台后端与数据库实施计划

> **For agentic workers:** 执行此计划的子技能要求是按任务逐项实现并核验。此工作区不是 Git 仓库，直接在当前目录工作。

**目标：** 为现有 Vue 原型实现 Spring Boot 3 + MySQL + Redis + JWT + AI 适配器后端，并将主要页面切换为真实 API 数据。

**架构：** 采用分层模块化单体，统一响应与异常；MySQL 为业务数据源，Redis 作为可选缓存/短期状态；JWT 做无状态认证和角色访问控制。

**技术栈：** Java 17、Spring Boot 3、Maven、MyBatis-Plus、MySQL 8、Redis 5、JWT、Vue 3 / Vite。

**设计说明：** `docs/superpowers/specs/2026-11-11-campus-exam-platform-backend-design.md`

## 全局约束

- 所有服务配置、数据库口令、JWT 秘钥、AI 秘钥均通过本地环境变量配置，不提交真实值。
- 模块化单体，不引入微服务部署要求。
- MySQL 持久化用户、题库、作答、计划、资源和社区内容；演示种子题为原创示例，不复制第三方题库。
- Redis 不可用时服务应能正常启动，只有缓存能力降级。
- AI 服务未配置时返回明确的中文提示。
- 对前端接口保持 `/api` 前缀、统一 JSON 格式、中文错误信息、JWT bearer 认证。

## 关键风险检查

- JDK 版本不兼容：安装目录内 JDK 17 后固定 Maven JAVA_HOME。
- MySQL/Redis 未运行：提供启动脚本与连接诊断，禁止覆盖现有数据目录。
- 注册口令弱/重复邮箱：BCrypt、邮箱唯一约束、参数校验。
- 未授权角色访问：JWT 过滤器和接口级角色约束。
- AI 服务未配置/超时：可配置适配器、超时和明确降级响应。
- 多人/空数据列表：分页、空列表与筛选保持稳定响应。

## 文件结构与任务

### Task 1：运行环境与 Spring 项目骨架

**文件：** `backend/pom.xml`、`backend/src/main/java/.../CampusExamApplication.java`、`backend/src/main/resources/application.yml`、`.gitignore`、`README.md`。JDK 17 归档放入 `D:\项目包和工具` 并解压安装；不改机器级执行策略。

- [ ] 安装或定位 JDK 17；使用 Maven 3.9.16 建立 Spring Boot 3 项目骨架。
- [ ] 配置 dev profile，默认连接本机 MySQL/Redis 地址，凭据仅读取环境变量。
- [ ] 验证 Maven 编译并启动 health/info 基础端点。

### Task 2：数据库 schema 与种子数据

**文件：** `backend/src/main/resources/db/schema.sql`、`seed.sql`、数据库初始化脚本。

- [ ] 建立 user/role、question/category、paper/answer、practice/session、plan/task、study_record、resource/favorite、post/reply、audit_log 表与索引。
- [ ] 创建少量自有演示题、试卷、计划、资源、社区帖子和角色账号。
- [ ] 编写本机初始化步骤；仅首次为空库建库，执行前检查目标 schema，不清空既有数据库。

### Task 3：公共设施、JWT 与用户中心

**文件：** `backend/.../common/**`、`security/**`、`auth/**`、`user/**`、对应 mapper/entity/service/controller。

- [ ] 统一响应 `{code,message,data}`、校验错误和全局异常处理、CORS、分页与 OpenAPI。
- [ ] 注册、登录、当前用户；BCrypt 存储密码、JWT 签发/校验、角色权限。
- [ ] 个人资料、备考目标更新；统一 `/api/auth/**`、`/api/users/me`。

### Task 4：学习主路径 API

**文件：** `question/**`、`practice/**`、`plan/**`、`report/**`。

- [ ] 题目分类分页、按条件练习、提交答案、解析、收藏、错题。
- [ ] 备考计划和任务状态、学习记录；学习报告和薄弱项聚合。
- [ ] 真题试卷列表、模拟提交和结果概览。

### Task 5：资源、社区、教师和管理员

**文件：** `resource/**`、`community/**`、`teacher/**`、`admin/**`。

- [ ] 资料课程查询/收藏；帖子/回复创建、列表与教师审核。
- [ ] 教师学情、题库/资源维护 API；管理员用户、内容、统计 API。
- [ ] 每类写入接口执行服务端校验并验证角色权限。

### Task 6：Redis 与 AI 适配层

**文件：** `cache/**`、`ai/**`、配置与 README。

- [ ] Redis 缓存题目分类与热点题，配置 token 黑名单/短期上下文的过期策略。
- [ ] 兼容 OpenAI 风格的可配置 chat completion 接口，密钥由环境变量读取，设置超时。
- [ ] Redis/AI 未配置或不可达时服务仍可启动并明确反馈。

### Task 7：Vue API 客户端与页面接线

**文件：** `src/api/**`、`src/App.vue`、`src/main.js`、`src/pages.css`、`.env.example`。

- [ ] 统一 axios/fetch 客户端处理 base URL、JWT、超时、统一错误提示。
- [ ] 将登录注册、个人中心、练习提交、计划任务、报告、资源与社区切换至 API。
- [ ] 保留空态和加载/错误状态，角色导航匹配后端权限。

### Task 8：本机联调说明与交付

**文件：** `README.md`、启动/初始化脚本、`.env.example`。

- [ ] 记录 Java/Maven/MySQL/Redis/后端/Vue 启动顺序与排错方法。
- [ ] 运行 Maven package 和前端 build；在本机服务可用时检查注册登录、练习、计划基本流程。
- [ ] 汇总未配置 AI 密钥和学校 SSO 等明确限制。
