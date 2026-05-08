# Codex 工程约束
本文件用于约束 Codex 在 `microservice-sky-take-out` 仓库中的实现方式。执行任务前应先阅读当前代码、POM 与 `nacos-config` 模板，不能凭印象引入依赖或重写架构。
## 1. Maven 与依赖管理
- 不要乱下载依赖包。只有在任务确实需要且项目现有依赖无法满足时，才允许新增依赖。
- 新增依赖前必须先检查父工程 `pom.xml` 的 `dependencyManagement`、已有模块 `pom.xml` 和当前 Spring 版本矩阵。
- 子模块禁止为已由父工程或 BOM 管理的依赖硬编码 `version`。
- 项目当前基线为 Spring Boot `3.2.5`、Spring Cloud `2023.0.1`、Spring Cloud Alibaba `2023.0.1.0`、Java `17`。不得引入与该版本矩阵冲突的旧版 Spring Cloud、Netflix Hystrix、Ribbon 等同类组件。
- 对 Sentinel、Nacos、OpenFeign 等 Spring Cloud Alibaba 组件，优先使用 BOM 管理的 starter 或官方适配依赖；不能为了绕过编译错误随意更换大版本。
## 2. 模块边界
- `common-api` 只放跨服务契约：Feign Client、FallbackFactory、内部调用 DTO/VO、必要的轻量异常或配置。
- `common-api` 可以保留 Feign 所需的 `spring-web` 注解依赖，但不得引入 `spring-boot-starter-web`、Servlet 容器、数据库、Redis、MyBatis、Gateway 运行时等服务端运行依赖。
- FallbackFactory 只处理远程调用降级，不直接访问数据库、Redis、MQ 或业务 Service。
- 业务逻辑仍应留在对应服务模块，例如 `order-service`、`product-service`、`user-service`、`sky-server`。
- `gateway-service` 使用 Spring Cloud Gateway / WebFlux 体系，避免引入 MVC Servlet 运行时。
## 3. Nacos 与配置管理
- 环境相关或需要动态调整的配置，优先放在 `nacos-config/*.yaml` 模板中，或明确说明应在 Nacos 控制台维护。
- 本地 `src/main/resources/application.yml` 只保留应用启动、Nacos 导入、默认 profile 等最小静态配置。
- 配置文件统一使用 YAML / YML，不新增 `.properties`。
- Sentinel 控制台地址、传输端口、规则数据源、Nacos `data-id`、`group-id` 等不得硬编码在业务代码中。
- 新增 Nacos 配置模板时，应保持可本地启动的占位符形式，例如 `${NACOS_ADDR:127.0.0.1:8848}`。
## 4. 统一响应与异常处理
- 不新增第三套 `Result` 类型。当前仓库同时存在：
  - `com.sky.result.Result`：主要用于原 `sky-server` 管理端接口。
  - `com.sky.common.api.result.Result`：主要用于微服务拆分后的用户端、内部接口与 Feign 契约。
- 修改既有接口时保持该接口所在边界的现有 `Result` 类型，不做无关迁移。
- 新增微服务内部接口和 Feign 契约优先使用 `com.sky.common.api.result.Result`。
- Gateway 限流、鉴权等 WebFlux 异常处理器应返回统一 JSON 结构，并尽量复用现有 `Result.error(...)` 序列化结果；响应写出方式可以是 `Mono<Void>`，不强制方法签名返回 `Result<T>`。
- 不直接散落硬编码业务状态值。若现有 `Result` 仍使用 `1/0` 表示成功失败，应通过 `Result.success(...)`、`Result.error(...)` 创建响应，避免在业务代码中直接设置数字。
## 5. OpenFeign 与 Sentinel 降级
- 新增 Feign Client 必须放在 `common-api`，并与服务端内部 Controller 的路径、HTTP 方法、参数注解保持一致。
- Feign 降级优先使用 `FallbackFactory`，以保留触发降级的异常原因。
- FallbackFactory 位于 `common-api`，供所有调用方复用；服务提供方不应依赖降级逻辑。
- 降级日志应简洁，避免压测时对每次请求打印完整堆栈。需要异常详情时使用 debug 或只记录异常类型、消息和关键参数。
- 调用方服务需要在 Nacos 配置中开启 `feign.sentinel.enabled=true`，不能只改 Feign 接口注解。
## 6. Sentinel 实现边界
- 网关流控使用 Gateway 规则类型，例如 `gw-flow` 和 `gw-api-group`。
- 普通微服务资源保护使用 `flow`、`degrade` 等规则类型。
- Sentinel 规则持久化配置应从 `nacos-config` 模板或 Nacos 控制台维护，不在 Java 代码里硬编码规则作为最终方案。
- 如需临时本地验证规则，可写清楚这是临时验证代码，并在最终实现中移除或改为配置中心方案。
- `@SentinelResource` 只用于需要方法级资源名、业务兜底或特殊限流处理的核心方法；普通 HTTP 接口不必为了形式化覆盖全部添加。
## 7. 代码质量
- 项目已使用 Lombok。新增简单 DTO/VO 优先使用 Lombok，避免手写 Getter、Setter、ToString。
- 对公共类、配置类、FallbackFactory、异常处理器补充简洁中文 Javadoc。私有方法仅在逻辑不直观时补注释。
- 并发场景下不得使用非线程安全的可变静态状态保存请求数据、异常信息或 Sentinel 规则。
- 修改要聚焦当前任务，不做无关重构、格式化全仓文件或迁移历史包名。
- 提交前至少运行与改动范围匹配的 Maven 编译或测试；若因环境缺少服务、网络受限或依赖未缓存无法运行，需要在结果中说明。
