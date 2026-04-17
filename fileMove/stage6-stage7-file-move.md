# 阶段6与阶段7 文件变更记录

## 新创建文件

1. order-service/src/main/java/com/sky/order/constant/SentinelResourceConstants.java
2. order-service/src/main/java/com/sky/order/config/SentinelRuleConfig.java
3. order-service/src/main/java/com/sky/order/service/OrderService.java
4. order-service/src/main/java/com/sky/order/service/impl/OrderServiceImpl.java
5. product-service/src/main/java/com/sky/product/service/ProductCatalogService.java
6. product-service/src/main/java/com/sky/product/service/impl/ProductCatalogServiceImpl.java
7. product-service/src/main/java/com/sky/product/controller/ProductController.java
8. fileMove/stage6-stage7-file-move.md

## 移动文件

- 本阶段未发生文件位置移动。

## 说明

- 阶段6：在 order-service 的 Feign 调用入口增加 Sentinel QPS 限流规则，并在限流/远程异常时返回友好降级信息。
- 阶段7：补充最小业务链路中的商品列表接口，打通“登录 -> 商品列表 -> 提交订单”链路。
