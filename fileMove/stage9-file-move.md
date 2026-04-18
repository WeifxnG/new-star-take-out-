# 阶段9 文件变更记录

## 新创建文件

1. common-api/src/main/java/com/sky/common/api/dto/ProductDetailDTO.java
2. product-service/src/main/java/com/sky/product/config/RedisConfiguration.java
3. product-service/src/main/java/com/sky/product/controller/user/CategoryController.java
4. product-service/src/main/java/com/sky/product/controller/user/DishController.java
5. product-service/src/main/java/com/sky/product/controller/user/SetmealController.java
6. product-service/src/main/java/com/sky/product/mapper/CategoryMapper.java
7. product-service/src/main/java/com/sky/product/mapper/DishMapper.java
8. product-service/src/main/java/com/sky/product/mapper/DishFlavorMapper.java
9. product-service/src/main/java/com/sky/product/mapper/SetmealMapper.java
10. product-service/src/main/java/com/sky/product/service/CategoryService.java
11. product-service/src/main/java/com/sky/product/service/DishService.java
12. product-service/src/main/java/com/sky/product/service/SetmealService.java
13. product-service/src/main/java/com/sky/product/service/impl/CategoryServiceImpl.java
14. product-service/src/main/java/com/sky/product/service/impl/DishServiceImpl.java
15. product-service/src/main/java/com/sky/product/service/impl/SetmealServiceImpl.java
16. product-service/src/main/resources/mapper/CategoryMapper.xml
17. product-service/src/main/resources/mapper/DishMapper.xml
18. product-service/src/main/resources/mapper/SetmealMapper.xml
19. user-service/src/main/java/com/sky/user/config/RedisConfiguration.java
20. user-service/src/main/java/com/sky/user/config/WebMvcConfiguration.java
21. user-service/src/main/java/com/sky/user/controller/user/AddressBookController.java
22. user-service/src/main/java/com/sky/user/controller/user/ShoppingCartController.java
23. user-service/src/main/java/com/sky/user/controller/user/ShopController.java
24. user-service/src/main/java/com/sky/user/controller/user/UserController.java
25. user-service/src/main/java/com/sky/user/interceptor/UserContextInterceptor.java
26. user-service/src/main/java/com/sky/user/mapper/AddressBookMapper.java
27. user-service/src/main/java/com/sky/user/mapper/ShoppingCartMapper.java
28. user-service/src/main/java/com/sky/user/mapper/UserMapper.java
29. user-service/src/main/java/com/sky/user/service/AddressBookService.java
30. user-service/src/main/java/com/sky/user/service/ShoppingCartService.java
31. user-service/src/main/java/com/sky/user/service/UserService.java
32. user-service/src/main/java/com/sky/user/service/impl/AddressBookServiceImpl.java
33. user-service/src/main/java/com/sky/user/service/impl/ShoppingCartServiceImpl.java
34. user-service/src/main/java/com/sky/user/service/impl/UserServiceImpl.java
35. user-service/src/main/resources/mapper/AddressBookMapper.xml
36. user-service/src/main/resources/mapper/ShoppingCartMapper.xml
37. user-service/src/main/resources/mapper/UserMapper.xml
38. fileMove/stage9-file-move.md

## 修改文件

1. common-api/src/main/java/com/sky/common/api/client/ProductFeignClient.java
2. product-service/pom.xml
3. product-service/src/main/java/com/sky/product/ProductServiceApplication.java
4. product-service/src/main/java/com/sky/product/controller/ProductInnerController.java
5. product-service/src/main/java/com/sky/product/service/ProductCatalogService.java
6. product-service/src/main/java/com/sky/product/service/impl/ProductCatalogServiceImpl.java
7. product-service/src/main/resources/application.yml
8. user-service/pom.xml
9. user-service/src/main/java/com/sky/user/UserServiceApplication.java
10. user-service/src/main/java/com/sky/user/security/JwtTokenService.java
11. user-service/src/main/resources/application.yml
12. gateway-service/src/main/java/com/sky/gateway/filter/JwtAuthGlobalFilter.java

## 本阶段说明

- product-service 完成 C 端商品域核心能力迁移：分类、菜品、套餐查询接口与对应 Service/Mapper/XML 落地。
- product-service 增加内部商品明细接口 `/product/inner/dish/{id}` 与 `/product/inner/setmeal/{id}`。
- common-api 增加 `ProductDetailDTO`，并扩展 `ProductFeignClient` 明细查询契约。
- user-service 完成 C 端用户域核心能力迁移：用户微信登录、地址簿、购物车、店铺状态。
- 购物车不再跨域直查商品表，改为通过 Feign 调用 product-service 获取菜品/套餐信息。
- user-service 增加用户上下文拦截器，通过网关透传的 `X-User-Id` 写入 `BaseContext`。
- 网关白名单补充 `/user/user/login`，保证微信登录入口可访问。
- 本阶段涉及模块已执行 Maven 编译校验并通过。
