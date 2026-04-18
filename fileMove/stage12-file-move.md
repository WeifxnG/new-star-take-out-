# 阶段12 文件变更记录

## 新创建文件

1. fileMove/stage12-file-move.md
2. nacos-config/STAGE12-VERIFY.md

## 删除文件

1. sky-server/src/main/java/com/sky/controller/user/AddressBookController.java
2. sky-server/src/main/java/com/sky/controller/user/CategoryController.java
3. sky-server/src/main/java/com/sky/controller/user/DishController.java
4. sky-server/src/main/java/com/sky/controller/user/OrderController.java
5. sky-server/src/main/java/com/sky/controller/user/SetmealController.java
6. sky-server/src/main/java/com/sky/controller/user/ShopController.java
7. sky-server/src/main/java/com/sky/controller/user/ShoppingCartController.java
8. sky-server/src/main/java/com/sky/controller/user/UserController.java
9. sky-server/src/main/java/com/sky/service/AddressBookService.java
10. sky-server/src/main/java/com/sky/service/OrderService.java
11. sky-server/src/main/java/com/sky/service/ShoppingCartService.java
12. sky-server/src/main/java/com/sky/service/UserService.java
13. sky-server/src/main/java/com/sky/service/impl/AddressBookServiceImpl.java
14. sky-server/src/main/java/com/sky/service/impl/OrderServiceImpl.java
15. sky-server/src/main/java/com/sky/service/impl/ShoppingCartServiceImpl.java
16. sky-server/src/main/java/com/sky/service/impl/UserServiceImpl.java
17. sky-server/src/main/java/com/sky/mapper/AddressBookMapper.java
18. sky-server/src/main/java/com/sky/mapper/OrderDetailMapper.java
19. sky-server/src/main/java/com/sky/mapper/OrderMapper.java
20. sky-server/src/main/java/com/sky/mapper/ShoppingCartMapper.java
21. sky-server/src/main/resources/mapper/AddressBookMapper.xml
22. sky-server/src/main/resources/mapper/OrderDetailMapper.xml
23. sky-server/src/main/resources/mapper/OrderMapper.xml
24. sky-server/src/main/resources/mapper/ShoppingCartMapper.xml

## 修改文件

1. gateway-service/src/main/resources/application.yml

## 本阶段说明

- 执行了 sky-server 残留清退，删除已经迁移到 user-service、product-service、order-service 的旧 C 端实现，保留 admin 端逻辑。
- 在网关补充了旧路径兼容转发：`/api/user/category/**`、`/api/user/dish/**`、`/api/user/setmeal/**` 转发到 product-service。
- 执行构建回归命令：`mvn -pl common-api,gateway-service,user-service,product-service,order-service,sky-server -am compile -DskipTests`，结果 `BUILD SUCCESS`。
- 运行时联调前置检查结果：本机 `127.0.0.1:88` 不可达（网关未启动），详细联调命令已写入 `nacos-config/STAGE12-VERIFY.md`。
