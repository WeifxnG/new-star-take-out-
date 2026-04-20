Steps

盘点与冻结
输出 sky-pojo 全量类型清单，逐个打标签：内部类 / 契约类 / 管理域类。

Phase A 契约先行（阻塞后续）
把 OrderFeignClient 当前引用的 com.sky.dto/com.sky.vo 契约迁入 common-api。
目标：common-api 不再依赖 sky-pojo。
参考：OrderFeignClient.java:5

Phase B 提供方与消费方双向适配（依赖 2）
order-service controller 边界做 DTO/VO 映射；sky-server 改成只依赖 common-api 契约。

Phase C 服务内模型下沉（依赖 3，可并行）
user-service、product-service、order-service 分域下沉 entity/内部 dto/vo，并同步修改 Mapper XML 类型全限定名。

Phase D sky-server 管理域收口（依赖 4）
员工/报表等管理域模型归属 sky-server，自身模型不再依赖 sky-pojo。

Phase E 清理依赖（依赖 5）
分模块移除 sky-pojo 依赖，最后评估是否删除 sky-pojo 模块。

Phase F 验证与灰度（依赖 6）
模块级编译 -> 全量构建 -> Feign 链路回归 -> 核心业务冒烟（登录、加购、下单、支付回调、管理端订单与报表）。

执行结果（2026-04-20）

- Phase E 已完成
	- 已移除依赖：user-service、product-service、order-service、sky-server 对 sky-pojo 的直接依赖。
	- 补齐下沉模型：sky-server 新增 Category/Dish/Setmeal/User 相关 DTO/Entity/VO，本地化管理端模型来源。
	- 评估结论：sky-pojo 模块当前已无业务模块直接依赖，可进入“保留模块观测期”；待一轮联调稳定后再执行物理删除。

- Phase F 已完成（当前仓库可执行范围）
	- 编译与构建：`mvn clean verify` 通过。
	- Feign 契约静态回归：
		- `OrderFeignClient` 对应 `order-service` `OrderInnerController` 路由全部匹配。
		- `ProductFeignClient` 对应 `product-service` `ProductInnerController` 路由匹配。
		- `UserInnerFeignClient` 对应 `user-service` `UserInnerController` 路由匹配。
		- `SkyServerNotifyFeignClient` 对应 `sky-server` `WebSocketDelegateController` 路由匹配。
	- 运行时冒烟：
		- order-service 启动成功，`/actuator/health` 返回 `{"status":"UP"}`。
		- user-service 启动成功，`/actuator/health` 返回 `{"status":"UP"}`。
		- product-service 启动成功，`/actuator/health` 返回 `{"status":"UP"}`。
		- sky-server 启动成功，`/internal/websocket/push` 返回 `{"code":1,"msg":null,"data":null}`。

- 尚未覆盖（需前端 Token 与完整业务数据）
	- 网关侧登录 -> 加购 -> 下单 -> 支付回调全链路。
	- 管理端订单处理/报表页面级交互验证。