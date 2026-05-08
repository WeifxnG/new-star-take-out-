# JMeter Sentinel 压测方案

本方案用于验证 Gateway 网关限流、服务内限流和 Feign 降级。执行前请先按 `.github/sentinel-manual-config.md` 在 Nacos 中创建规则。

## 1. 前置条件

- Nacos 已启动，配置模板已导入对应 Data ID。
- Sentinel Dashboard 地址为 `http://localhost:8090`。
- 至少启动以下服务：
  - `gateway-service`
  - `user-service`
  - `product-service`
  - `order-service`
  - `sky-server`
- Gateway 对外端口默认 `88`。

## 2. 网关限流压测

### Nacos 规则

Data ID：`gateway-service-gateway-flow-rules`

```json
[
  {
    "resource": "user-service-route",
    "resourceMode": 0,
    "grade": 1,
    "count": 5,
    "intervalSec": 1,
    "controlBehavior": 0
  }
]
```

### JMeter 线程组

- Thread Group
  - Number of Threads：`20`
  - Ramp-up period：`5`
  - Loop Count：`100`
- HTTP Request
  - Method：`GET`
  - Protocol：`http`
  - Server Name：`127.0.0.1`
  - Port：`88`
  - Path：`/api/user/shop/status`
- Listener
  - Summary Report
  - View Results Tree

### 预期结果

- 未超过阈值的请求返回业务 JSON。
- 超过阈值的请求返回 HTTP `429`。
- 响应体类似：

```json
{
  "code": 0,
  "msg": "请求过于频繁，请稍后再试",
  "data": null
}
```

## 3. 服务内限流压测

### Nacos 规则

Data ID：`user-service-flow-rules`

```json
[
  {
    "resource": "user-shop-status",
    "grade": 1,
    "count": 5,
    "strategy": 0,
    "controlBehavior": 0
  }
]
```

### JMeter 线程组

可复用网关限流线程组，入口仍使用：

```text
GET http://127.0.0.1:88/api/user/shop/status
```

如果网关规则和服务内规则同时开启，建议先把网关 QPS 调高到 `100`，避免请求在网关层就被拦截，影响服务内限流判断。

### 预期结果

- 请求进入 `user-service` 后命中 `user-shop-status` 资源。
- 服务内限流返回：

```json
{
  "code": 0,
  "msg": "请求过于频繁，请稍后再试",
  "data": null
}
```

## 4. Feign 降级验证

### 方式一：停止被调用服务

1. 启动 `gateway-service`、`order-service`、`user-service`。
2. 停止 `product-service`。
3. 使用 JMeter 或 Postman 请求会触发商品 Feign 调用的接口，例如下单链路：

```text
POST http://127.0.0.1:88/api/order/submit
```

请求体按项目下单接口实际字段填写。

### 预期结果

- 调用方不抛出未处理的 500 堆栈。
- 响应为 `Result.error(...)` 结构。
- 日志中出现 `product-service 调用降级` 或对应 Feign Client 的降级提示。

### 方式二：通过 Sentinel 规则触发

给调用方或被调用方相关资源配置较低 QPS，例如：

Data ID：`product-service-flow-rules`

```json
[
  {
    "resource": "product-inner-get-dish-by-id",
    "grade": 1,
    "count": 1,
    "strategy": 0,
    "controlBehavior": 0
  }
]
```

高并发请求触发商品内部接口后，观察调用方是否进入 Feign FallbackFactory。

## 5. 记录项

压测后记录以下信息：

- Sentinel Dashboard 中通过 QPS、拒绝 QPS。
- JMeter Summary Report 中请求总数、错误率、平均响应时间、P95。
- 被限流响应是否统一 JSON。
- Feign 降级日志是否能定位到具体 Client。
