# Stage12 联调回归执行说明

## 已执行结果

1. 代码清理与路由兼容改造已完成。
2. 构建回归已通过：

```powershell
mvn -pl common-api,gateway-service,user-service,product-service,order-service,sky-server -am compile -DskipTests
```

3. 本机运行时前置检查：

```powershell
(Test-NetConnection -ComputerName 127.0.0.1 -Port 88 -WarningAction SilentlyContinue).TcpTestSucceeded
```

当前结果为 `False`（网关未启动），因此本次会话未直接发起 HTTP 联调请求。

## 启动后建议执行的网关联调命令

> 以下命令默认网关地址为 `http://127.0.0.1:88`。

### 1) 健康检查

```powershell
Invoke-WebRequest -Uri "http://127.0.0.1:88/actuator/health" -Method Get
```

### 2) 旧路径兼容校验（product-service）

```powershell
# 需要替换 TOKEN 为有效用户 token
$headers = @{ Authorization = "Bearer TOKEN" }

Invoke-WebRequest -Uri "http://127.0.0.1:88/api/user/category/list?type=1" -Headers $headers -Method Get
Invoke-WebRequest -Uri "http://127.0.0.1:88/api/user/dish/list?categoryId=1" -Headers $headers -Method Get
Invoke-WebRequest -Uri "http://127.0.0.1:88/api/user/setmeal/list?categoryId=1" -Headers $headers -Method Get
```

### 3) 订单兼容路径校验（order-service）

```powershell
# 需要替换 TOKEN 为有效用户 token
$headers = @{ Authorization = "Bearer TOKEN" }

Invoke-WebRequest -Uri "http://127.0.0.1:88/api/user/order/historyOrders?page=1&pageSize=10" -Headers $headers -Method Get
```

## 验收标准

1. 旧路径 `/api/user/category/**`、`/api/user/dish/**`、`/api/user/setmeal/**` 返回正常业务结果，不再命中 user-service。
2. 旧路径 `/api/user/order/**` 返回 order-service 订单接口结果。
3. sky-server 不再包含用户端业务控制器和用户端订单实现代码。
