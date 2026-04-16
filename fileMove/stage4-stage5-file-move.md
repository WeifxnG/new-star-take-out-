# 阶段4与阶段5 文件变更记录

## 新创建文件

1. common-api/src/main/java/com/sky/common/api/constant/HeaderConstants.java
2. common-api/src/main/java/com/sky/common/api/dto/ProductDTO.java
3. common-api/src/main/java/com/sky/common/api/dto/OrderSubmitRequestDTO.java
4. common-api/src/main/java/com/sky/common/api/dto/UserLoginRequestDTO.java
5. common-api/src/main/java/com/sky/common/api/vo/OrderSubmitVO.java
6. common-api/src/main/java/com/sky/common/api/vo/UserLoginVO.java
7. common-api/src/main/java/com/sky/common/api/client/ProductFeignClient.java
8. product-service/src/main/java/com/sky/product/controller/ProductInnerController.java
9. order-service/src/main/java/com/sky/order/config/FeignHeaderRelayInterceptor.java
10. order-service/src/main/java/com/sky/order/controller/OrderController.java
11. user-service/src/main/java/com/sky/user/security/JwtTokenService.java
12. user-service/src/main/java/com/sky/user/controller/UserAuthController.java
13. gateway-service/src/main/java/com/sky/gateway/filter/JwtAuthGlobalFilter.java
14. fileMove/stage4-stage5-file-move.md

## 移动文件

- 本阶段未发生文件位置移动。

## 说明

- 阶段4已将 Feign 接口和跨服务 DTO/VO 统一放入 common-api。
- 阶段5在网关增加 JWT 鉴权，在 order-service 增加 Feign 请求头透传。
