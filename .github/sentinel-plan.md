# Sentinel 集成与 JMeter 压测计划
## 1. 目标
为当前 Spring Cloud 微服务项目集成 Alibaba Sentinel，实现：
- `gateway-service` 网关入口限流与统一 JSON 限流响应。
- OpenFeign 调用链的熔断降级。
- `sky-server`、`order-service`、`product-service`、`user-service` 的服务内资源保护。
- Sentinel 规则从 Nacos 读取，避免规则只保存在 Sentinel 控制台内存中。
- 输出可执行的 JMeter 压测方案，用于验证网关限流和 Feign 降级。
## 2. 当前项目基线
- 父工程：Spring Boot `3.2.5`、Spring Cloud `2023.0.1`、Spring Cloud Alibaba `2023.0.1.0`、Java `17`。
- 注册与配置中心：Nacos，模板位于 `nacos-config/*.yaml`。
- 网关：`gateway-service`，基于 Spring Cloud Gateway / WebFlux。
- 服务：`sky-server`、`order-service`、`product-service`、`user-service`。
- 跨服务契约：`common-api`，包含 Feign Client、DTO/VO、FallbackFactory。
- 公共基础：`sky-common`。
## 3. 合理性结论
原计划方向合理，但需要收紧以下点：
- 依赖不能泛化为“所有模块都加”。只给实际需要接入 Sentinel 的运行时服务添加依赖，`common-api` 仅保留 Feign 降级所需最小依赖。
- Gateway 不应引入 MVC Servlet 体系。限流响应处理必须使用 WebFlux 写出方式。
- `common-api` 不能被“完全禁止 Spring Web 依赖”卡死，因为 Feign MVC 注解依赖 `spring-web`；真正禁止的是 Web 容器和服务端运行依赖。
- Sentinel 规则持久化不是把规则写在 Java 代码里，而是通过 Nacos DataSource 读取 JSON 规则。
- Feign 熔断需要调用方配置 `feign.sentinel.enabled=true`，只写 `fallbackFactory` 不够。
- JMeter 验证必须明确压测入口、规则资源名、预期结果和恢复验证，否则只能算说明文档。
## 4. 阶段一：依赖核对与补齐
1. 检查父工程 `pom.xml` 是否已经导入 `spring-cloud-alibaba-dependencies`，当前已存在则不重复添加。
2. 在运行时服务中确认 Sentinel starter：
   - `gateway-service`
   - `sky-server`
   - `order-service`
   - `product-service`
   - `user-service`
3. 如需要 Nacos 持久化数据源，确认运行时服务是否具备 `sentinel-datasource-nacos` 能力。若 starter 未传递该依赖，再按 BOM 管理方式补充 `com.alibaba.csp:sentinel-datasource-nacos`，不写版本号。
4. `common-api` 只保留 Feign 降级必要依赖，不引入 `spring-boot-starter-web`、数据库、Redis、MyBatis 或 Gateway 运行时。
5. 不新增 Hystrix、Resilience4j、Ribbon 等与当前方案重复的组件。
验收标准：
- `mvn -pl gateway-service,user-service,product-service,order-service,sky-server -am compile` 能通过，或明确说明失败原因。
- 子模块新增依赖没有手写由 BOM 管理的版本号。
## 5. 阶段二：Nacos 配置模板
在 `nacos-config` 中维护各服务 Sentinel 配置模板。
### Gateway 模板
`nacos-config/gateway-service-dev.yaml` 应包含：
- `spring.cloud.sentinel.eager=true`
- `spring.cloud.sentinel.transport.dashboard`
- `spring.cloud.sentinel.transport.port`
- `spring.cloud.sentinel.datasource.*.nacos`
- 网关流控规则 `rule-type: gw-flow`
- 网关 API 分组规则 `rule-type: gw-api-group`
Gateway 规则建议使用 JSON，示例：
```json
[
  {
    "resource": "order_route",
    "resourceMode": 0,
    "grade": 1,
    "count": 5,
    "intervalSec": 1,
    "controlBehavior": 0
  }
]
```
### 普通服务模板
`user-service`、`product-service`、`order-service`、`sky-server` 的 Nacos 模板应包含：
- Sentinel dashboard 和 transport port。
- `flow-rules`：`rule-type: flow`。
- `degrade-rules`：`rule-type: degrade`。
- 需要 Feign 降级的调用方增加 `feign.sentinel.enabled=true`。
普通流控规则示例：
```json
[
  {
    "resource": "/user/shop/status",
    "grade": 1,
    "count": 5,
    "strategy": 0,
    "controlBehavior": 0
  }
]
```
验收标准：
- Sentinel 控制台启动后，各服务能注册到控制台。
- Nacos 中对应 `data-id` 存在 JSON 规则后，服务能加载规则。
## 6. 阶段三：Gateway 限流响应
1. 在 `gateway-service` 中注册 Gateway/WebFlux 的限流回调或 `BlockRequestHandler`。
2. 被 Sentinel 拦截时返回 HTTP `429`，响应体保持项目统一 JSON 结构，例如：
```json
{
  "code": 0,
  "msg": "请求过于频繁，请稍后再试",
  "data": null
}
```
3. 响应头设置 `Content-Type: application/json;charset=UTF-8`。
4. 处理器不得保存请求级可变静态状态。
验收标准：
- 超过网关 QPS 规则时返回 JSON，而不是默认错误页。
- 未触发限流时请求能正常转发到后端服务。
## 7. 阶段四：Feign 熔断降级
1. 为现有 Feign Client 补充或核对 `fallbackFactory`：
   - `OrderFeignClient`
   - `ProductFeignClient`
   - `UserInnerFeignClient`
   - `SkyServerNotifyFeignClient`
2. FallbackFactory 放在 `common-api`，返回与 Feign 接口一致的 `Result.error(...)`。
3. Fallback 日志只记录必要上下文，避免压测中大量异常堆栈。
4. 调用方服务在 Nacos 模板中开启 `feign.sentinel.enabled=true`。
验收标准：
- 停止被调用服务或配置熔断规则后，调用方能收到降级响应。
- 降级响应不会导致调用方空指针或二次异常。
## 8. 阶段五：服务内资源保护
1. 优先通过 HTTP URL 自动资源名配置普通限流规则。
2. 对需要稳定资源名或业务兜底的核心方法，再添加 `@SentinelResource`。
3. `blockHandler` 只处理限流、热点等 Sentinel 阻断异常。
4. `fallback` 只处理业务异常兜底。
5. 方法签名必须符合 Sentinel 要求，返回类型与原方法兼容。
验收标准：
- 命中限流规则时返回统一错误响应。
- 业务异常走 fallback 时不吞掉关键日志。
- 没有把生产规则硬编码进 Java 初始化代码。
## 9. 阶段六：JMeter 压测方案
建议至少准备两组压测。
### 网关限流验证
- 入口：通过 `gateway-service` 访问一个稳定接口，例如用户端店铺状态或订单查询接口。
- 线程组：`20` 线程，`10` 秒 ramp-up，循环 `30` 秒。
- Sentinel 规则：对对应 Gateway route 或 API group 设置 QPS `5`。
- 预期结果：
  - 正常请求返回业务 JSON。
  - 超过阈值的请求返回 HTTP `429` 和统一限流 JSON。
  - Sentinel 控制台实时监控能看到通过 QPS 与拒绝 QPS。
### Feign 降级验证
- 入口：选择一个会触发 Feign 调用的接口，例如下单、购物车、订单管理聚合查询。
- 方法一：临时停止被调用服务，验证 FallbackFactory 响应。
- 方法二：在 Sentinel 配置中给调用方资源配置低阈值熔断或流控规则。
- 预期结果：
  - 调用方接口不出现 500 堆栈透出。
  - 响应包含明确的降级错误信息。
  - 日志能定位触发降级的 Feign Client 和方法。
## 10. 推荐执行顺序
1. 先核对 POM 和依赖树，保证依赖来自现有 BOM。
2. 再完善 `nacos-config` 模板和需要在 Nacos 控制台创建的 JSON 规则。
3. 实现 Gateway 限流 JSON 响应。
4. 实现或核对 Feign FallbackFactory。
5. 只对核心业务方法补充 `@SentinelResource`。
6. 编译验证。
7. 用 JMeter 按网关限流、Feign 降级两条路径验收。
