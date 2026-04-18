# 阶段8 文件变更记录

## 新创建文件

1. common-api/src/main/java/com/sky/common/api/client/OrderFeignClient.java
2. common-api/src/main/java/com/sky/common/api/client/SkyServerNotifyFeignClient.java
3. common-api/src/main/java/com/sky/common/api/dto/OrderMetricsQueryDTO.java
4. common-api/src/main/java/com/sky/common/api/dto/WebSocketPushDTO.java
5. order-service/src/main/java/com/sky/order/mapper/OrderMapper.java
6. order-service/src/main/java/com/sky/order/mapper/OrderDetailMapper.java
7. order-service/src/main/resources/mapper/OrderMapper.xml
8. order-service/src/main/resources/mapper/OrderDetailMapper.xml
9. order-service/src/main/java/com/sky/order/service/OrderManagementService.java
10. order-service/src/main/java/com/sky/order/service/impl/OrderManagementServiceImpl.java
11. order-service/src/main/java/com/sky/order/controller/OrderInnerController.java
12. order-service/src/main/java/com/sky/order/controller/PayNotifyController.java
13. sky-server/src/main/java/com/sky/service/AdminOrderService.java
14. sky-server/src/main/java/com/sky/service/impl/AdminOrderServiceImpl.java
15. sky-server/src/main/java/com/sky/controller/internal/WebSocketDelegateController.java
16. fileMove/stage8-file-move.md

## 删除文件

1. sky-server/src/main/java/com/sky/controller/notify/PayNotifyController.java

## 本阶段说明

- 新增 `OrderFeignClient`，将 sky-server 管理端订单、报表、工作台中的订单统计查询委托到 order-service。
- 将支付回调处理逻辑迁移到 order-service，并通过网关新增 `/notify/**` 路由转发。
- 在 order-service 中增加 WebSocket 委托能力，通过 Feign 调用 sky-server 的内部推送接口。
- 为保证可编译运行，补充了 order-service 的订单 Mapper 与 MyBatis 映射文件。
- Feign 调用统一改为基于服务名发现，按 Nacos 进行服务发现（不再使用固定 URL）。