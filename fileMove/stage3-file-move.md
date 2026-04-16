# 阶段3 文件变更记录

## 新创建文件

1. gateway-service/src/main/java/com/sky/gateway/filter/RequestLogGlobalFilter.java
2. fileMove/stage3-file-move.md
3. user-service/src/main/java/com/sky/user/controller/TestController.java

## 移动文件

- 本阶段未发生文件位置移动。

## 说明

- 阶段 3 按要求先跑通裸路由，不加鉴权。
- JWT 鉴权逻辑将在阶段 5 再引入。
- 本次补充将网关三条路由统一调整为 /api 前缀，对下游通过 StripPrefix 保持原路径不变。
