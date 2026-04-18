# 阶段10 文件变更记录

## 新创建文件

1. common-api/src/main/java/com/sky/common/api/client/UserInnerFeignClient.java
2. common-api/src/main/java/com/sky/common/api/dto/UserAddressDTO.java
3. common-api/src/main/java/com/sky/common/api/dto/ShoppingCartItemDTO.java
4. user-service/src/main/java/com/sky/user/controller/internal/UserInnerController.java
5. order-service/src/main/java/com/sky/order/interceptor/UserContextInterceptor.java
6. order-service/src/main/java/com/sky/order/config/WebMvcConfiguration.java
7. fileMove/stage10-file-move.md

## 修改文件

1. user-service/src/main/java/com/sky/user/config/WebMvcConfiguration.java
2. user-service/src/main/java/com/sky/user/service/ShoppingCartService.java
3. user-service/src/main/java/com/sky/user/service/impl/ShoppingCartServiceImpl.java
4. order-service/src/main/java/com/sky/order/controller/OrderController.java
5. order-service/src/main/java/com/sky/order/service/OrderService.java
6. order-service/src/main/java/com/sky/order/service/impl/OrderServiceImpl.java
7. gateway-service/src/main/resources/application.yml

## 本阶段说明

- 在 common-api 中新增 user-service 内部调用契约，order-service 可通过 Feign 获取地址簿、购物车、清空购物车与再来一单批量入车能力。
- user-service 增加内部控制器 `UserInnerController`，并补齐购物车批量写入服务方法，供 order-service 调用。
- order-service 将用户端订单接口由最小链路升级为完整链路：下单、支付、历史订单、订单详情、取消订单、再来一单、催单。
- order-service 的下单流程已改为通过 Feign 调用 user-service 获取地址簿和购物车，符合“服务只操作本域表”原则。
- 催单与来单提醒通过 `SkyServerNotifyFeignClient` 委托 sky-server WebSocket 推送。
- order-service 增加用户上下文拦截器，将网关透传的 `X-User-Id` 写入 `BaseContext`，供订单业务逻辑统一读取。
- gateway-service 新增 `/api/user/order/**` 兼容路由，老路径可转发到 order-service 的新订单实现。
- 本阶段代码已执行 Maven 编译校验并通过。
