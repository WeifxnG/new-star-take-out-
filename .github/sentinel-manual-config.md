# Sentinel 手动配置清单

本文件记录需要你在 Nacos 或 Sentinel 控制台手动维护的配置。代码中不硬编码生产限流规则。

## 1. 基础服务

启动或确认以下服务可访问：

- Nacos：`${NACOS_ADDR:127.0.0.1:8848}`
- Sentinel Dashboard：`${SENTINEL_DASHBOARD:localhost:8090}`
- Nacos group：`${NACOS_GROUP:SKY_GROUP}`
- Nacos namespace：`${NACOS_NAMESPACE:public}`

## 2. Gateway 规则

在 Nacos 中创建 Data ID：`gateway-service-gateway-flow-rules`，Group：`SKY_GROUP`，格式：JSON。

示例规则，对网关 `user-service-route` 做 QPS 5 限流：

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

在 Nacos 中创建 Data ID：`gateway-service-gateway-api-group-rules`，Group：`SKY_GROUP`，格式：JSON。

示例 API 分组规则：

```json
[
  {
    "apiName": "user_shop_status_api",
    "predicateItems": [
      {
        "pattern": "/api/user/shop/status",
        "matchStrategy": 0
      }
    ]
  }
]
```

如需按 API 分组限流，将 `gateway-service-gateway-flow-rules` 中的 `resource` 改为 `user_shop_status_api`，并将 `resourceMode` 改为 `1`。

## 3. 普通服务流控规则

以下 Data ID 都在 Nacos `SKY_GROUP` 下创建，格式为 JSON。

### user-service-flow-rules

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

### product-service-flow-rules

```json
[
  {
    "resource": "product-inner-get-dish-by-id",
    "grade": 1,
    "count": 10,
    "strategy": 0,
    "controlBehavior": 0
  }
]
```

可选资源名：

- `product-inner-get-by-id`
- `product-inner-get-dish-by-id`
- `product-inner-get-setmeal-by-id`

### order-service-flow-rules

```json
[
  {
    "resource": "order-submit",
    "grade": 1,
    "count": 3,
    "strategy": 0,
    "controlBehavior": 0
  }
]
```

### sky-server-flow-rules

```json
[
  {
    "resource": "admin-workspace-business-data",
    "grade": 1,
    "count": 5,
    "strategy": 0,
    "controlBehavior": 0
  }
]
```

## 4. 熔断规则

以下 Data ID 可先创建为空数组，后续按压测结果调整：

- `user-service-degrade-rules`
- `product-service-degrade-rules`
- `order-service-degrade-rules`
- `sky-server-degrade-rules`

空规则：

```json
[]
```

示例熔断规则，可用于 `order-submit`：

```json
[
  {
    "resource": "order-submit",
    "grade": 0,
    "count": 1000,
    "timeWindow": 10,
    "minRequestAmount": 5,
    "statIntervalMs": 1000,
    "slowRatioThreshold": 0.5
  }
]
```

## 5. 验证入口

网关限流验证：

- 请求：`GET http://127.0.0.1:88/api/user/shop/status`
- 期望：超过 QPS 阈值时返回 HTTP `429`，响应体为统一 JSON。

服务内限流验证：

- `GET /user/shop/status` 对应资源 `user-shop-status`
- `GET /product/inner/dish/{id}` 对应资源 `product-inner-get-dish-by-id`
- `POST /order/submit` 对应资源 `order-submit`
- `GET /admin/workspace/businessData` 对应资源 `admin-workspace-business-data`

Feign 降级验证：

- 停止被调用服务，例如停止 `product-service` 后触发下单或购物车链路。
- 期望调用方返回 `Result.error(...)`，日志中出现对应 Feign Client 的降级提示。
