# 后端代码分层整理实施计划

> 按用户已明确的“现在先归整代码”执行，采用当前会话内直接实施。

**目标：** 将现有 Spring Boot 后端整理为清晰的 Controller、Service、Mapper、Entity、DTO、VO 分层，同时保持现有 API 路径和响应语义。

**架构：** Controller 仅处理 HTTP 参数与响应；Service/ServiceImpl 承载业务编排；Mapper 集中持久化访问；Entity 映射数据库表；DTO/VO 分别表达请求与响应。JWT、安全、公共响应、异常、缓存及配置单独归类。

**技术栈：** Java 17、Spring Boot、Spring Security、MyBatis-Plus、JdbcTemplate、MySQL、Redis、JWT。

**范围：** 整理 `backend/src/main/java/edu/campus/gongkao` 下现有认证、用户、学习、管理和 AI 代码；不改变接口 URL、HTTP 方法、业务响应字段和 SQL 语义，不扩展新功能。

## 实施步骤

1. 盘点现有 Controller 的路由、请求类型、依赖及 SQL，保存现有 API 契约。
2. 建立 `controller/service/service.impl/mapper/entity/dto/vo/config/security/common/cache` 包结构，并迁移既有类、更新包名和 Mapper 扫描路径。
3. 将认证、用户资料、学习与内容、教师/管理员管理、AI 处理逻辑从 Controller 移入 ServiceImpl；Controller 保持薄接口层。
4. 将请求记录迁入 DTO、数据库对象迁入 Entity、返回视图对象迁入 VO；将自定义 JDBC 查询收拢到 Mapper。
5. 更新 README 的目录结构与职责说明，并运行 Maven 编译打包（跳过测试）确认分层调整未破坏构建。

## 保持不变的接口契约

- `/api/auth/**`、`/api/users/**`、题库/练习/计划/报告/试卷/资料/社区、教师/管理员及 AI 接口路径保持不变。
- 统一响应仍采用 `ApiResponse(code, message, data)`。
- 认证仍由现有 JWT 过滤器和 Spring Security 配置完成。
- 本次为结构重构，不新增业务行为，也不新增或运行测试。
