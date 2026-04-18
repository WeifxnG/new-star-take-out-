# 阶段11 文件变更记录

## 新创建文件

1. order-service/src/main/java/com/sky/order/task/OrderTask.java
2. fileMove/stage11-file-move.md

## 删除文件

1. sky-server/src/main/java/com/sky/task/OrderTask.java

## 修改文件

1. order-service/src/main/java/com/sky/order/OrderServiceApplication.java

## 本阶段说明

- 将订单定时任务从 sky-server 迁移到 order-service，确保订单域任务在订单服务内执行。
- order-service 启用调度能力（@EnableScheduling），承接超时订单取消与派送中订单自动完成逻辑。
- 删除 sky-server 中直接操作订单表的 `OrderTask`，避免跨领域表操作。