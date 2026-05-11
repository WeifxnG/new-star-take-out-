# New-star take-out

#### 介绍
新星餐饮 (Nova Catering) 是一款基于 Spring Cloud Alibaba 深度定制的高性能微服务外卖平台。本项目以经典的“苍穹外卖”业务为原型，通过微服务架构重构与企业级流量治理，解决了原单体项目在应对高并发场景时的性能瓶颈。

![输入图片说明](https://foruda.gitee.com/images/1778320479753556908/805229e7_16616076.png "屏幕截图 2026-05-09 175400.png")


# 技术栈

### 后端技术
- Java 17
- Spring Boot 3.2.5
- Spring Cloud 2023.0.1
- Spring Cloud Alibaba 2023.0.1.0
- Nacos
- Spring Cloud Gateway
- OpenFeign
- Sentinel
- MySQL
- Redis
- MyBatis
- PageHelper
- JWT
- WebSocket
### 前端技术
- Vue 2
- TypeScript
- Element UI
- Vue Router
- Vuex
- Axios
- ECharts


# 项目结构

```text
New-star take-out/

├── sky-server 管理端核心后端服务，提供员工、菜品、套餐、订单、报表、店铺与 WebSocket 推送能力
|
├── gateway-service API 网关服务，负责统一路由转发，并接入 Sentinel 网关限流与 JWT 校验
|
├── user-service 用户服务，提供用户登录、地址簿、购物车、店铺状态等 C 端接口及内部接口
|
├── product-service 商品服务，提供分类、菜品、套餐查询，以及商品内部查询和缓存能力
|
├── order-service 订单服务，负责下单、支付、历史订单、催单、后台订单处理与支付回调
|
├── common-api 微服务间公共 API 模块，定义 Feign 客户端、DTO/VO 与统一返回结构
|
├── sky-common 公共基础模块，提供常量、异常、JWT、OSS、微信支付、属性类等通用能力
|
├── frontend
│   └── project-sky-admin-vue-ts 管理端前端项目，包含页面、路由、状态管理、图表和 WebSocket 客户端
|
└── nacos-config Nacos 配置模板目录，存放各服务 dev 环境配置 Data ID 示例
```


#  **项目完整链路** 
![输入图片说明](https://foruda.gitee.com/images/1778336347150469737/e65734ee_16616076.png "屏幕截图")

# 整体改造思路
原始外卖系统通常会把管理端、用户端、订单、商品、支付都放在一个后端里。这个项目现在的结构更像是从单体向微服务演进：先把 C 端高流量、高变化、高隔离价值的模块拆出来，再通过网关和 Feign 把链路串起来。考虑效率和成本，拆分依据主要有几类：

* C 端流量明显高于管理端，用户浏览菜品、套餐、购物车、下单、催单等请求会集中出现在用餐高峰。

* 网关统一入口后，可以集中处理路由、JWT、限流、跨服务转发，避免每个服务重复处理入口逻辑。

* 商品查询是典型读多写少场景，适合单独扩容和缓存，项目里 product-service 已经有 @Cacheable。

* 订单是强业务流程模块，涉及下单、支付、状态流转、后台接单、催单、通知，失败影响面更大，适合独立治理。

* 用户、地址、购物车是 C 端链路的基础数据，访问频率高，也需要和订单链路解耦。

* 管理端操作频率较低，但业务面广，暂时保留在 sky-server 能降低一次性拆分成本。


## 各个服务设计的细节

1.  **product-service**  的设计重点是读性能和数据稳定性。用户端浏览菜单时，请求量会远高于后台维护商品。把用户端商品查询放进 product-service 后，可以单独加缓存、限流和扩容。后台商品维护仍在 sky-server，这说明当前项目是渐进式拆分，不是一次性完全按商品域重构。

2. **user-service**  的设计重点是用户上下文。订单服务下单时不应该直接查用户库或购物车表，而是通过用户服务提供的内部接口拿地址、购物车数据。这样订单服务依赖的是“用户服务能力”，不是用户服务的数据表结构。

3.  **order-service**  的设计重点是流程闭环。它需要调用用户服务拿地址和购物车，调用商品服务校验商品信息，调用 sky-server 推送后台 WebSocket 通知。订单服务成为 C 端交易链路的编排者，但不直接拥有用户和商品数据。

4.  **gateway-service**  的设计重点是入口治理。它把 /user/**、/order/**、商品相关路径等统一转发到对应服务，并集中处理 Sentinel 和 JWT。后续如果某个服务扩容或迁移，只要调整网关和注册中心，调用端不需要改。
5.  每个服务都设计了 **innerController** ，原因有几方面：
1.避免服务间调用复用前端接口，前端接口经常受页面需求影响，内部接口应该更稳定；
2.避免暴露内部能力给外部用户，例如订单统计、内部商品详情、WebSocket 推送不应该直接开放给客户端； 
3.方便后续做鉴权隔离，例如网关只暴露外部路径，/inner 或 /internal 只允许内网或服务账号访问。



# 部分功能相比原项目的优化（持续优化中）

1.  购物车中多个商品有部分下架时，用户下单时应该提醒用户并返回购物车界面删除购物车内下架商品

![输入图片说明](https://foruda.gitee.com/images/1778330463867228492/e569eefe_16616076.png "屏幕截图")

2.  用户催单一次后，再次催单有时间限制

![输入图片说明](https://foruda.gitee.com/images/1778330955265625951/949cccd9_16616076.png "屏幕截图")



# Nacos配置持久化sentinel规则

![输入图片说明](.github/%E5%B1%8F%E5%B9%95%E6%88%AA%E5%9B%BE%202026-05-09%20235339.png)

### nacos-config Nacos中配置各个服务的流控规则和熔断规则（图中举例gateway-service）

![输入图片说明](.github/%E5%B1%8F%E5%B9%95%E6%88%AA%E5%9B%BE%202026-05-10%20000856.png)


# jmeter压测

## 1.网关限流测试（order-submit接口，网关QPS阈值设为200）

测试目标：验证系统入口层是否能拦截瞬时高并发请求，保护后端服务。

![输入图片说明](.github/%E5%B1%8F%E5%B9%95%E6%88%AA%E5%9B%BE%202026-05-11%20201745.png)

结果：阈值内请求正常返回 200
超过阈值请求返回 429
后端服务没有被全部打满



注意：请求的地址，消息体和请求头携带信息如下图

![输入图片说明](.github/%E5%B1%8F%E5%B9%95%E6%88%AA%E5%9B%BE%202026-05-10%20170625.png)


### 2.下游服务限流测试（order-submit接口，不走网关，直接打到order-service）
测试目标：验证即使绕过网关或内部调用过载，服务自身也具备保护能力。

![输入图片说明](.github/%E5%B1%8F%E5%B9%95%E6%88%AA%E5%9B%BE%202026-05-10%20170821.png)

预期结果：超过服务级 QPS 阈值后触发 blockHandler，服务返回统一限流响应



注意：请求的地址，消息体和请求头携带信息如下图
![输入图片说明](.github/%E5%B1%8F%E5%B9%95%E6%88%AA%E5%9B%BE%202026-05-10%20171242.png)



## 3.单服务熔断测试（用户下单慢调用熔断测试）

测试目标：验证订单提交接口在响应变慢时，Sentinel 能触发慢调用比例熔断，避免慢请求堆积。

（以下代码是手动设置订单服务慢调用）

```
/**
     * 用户下单。
     *
     * @param ordersSubmitDTO 下单参数
     * @return 下单结果
     */
    @PostMapping("/submit")
    @SentinelResource(value = "order-submit", blockHandler = "submitBlockHandler")
    public ResponseEntity<Result<OrderSubmitVO>> submit(@RequestBody OrdersSubmitDTO ordersSubmitDTO) {
        log.info("用户下单，参数为：{}", ordersSubmitDTO);
        // 模拟慢调用
    try {
        Thread.sleep(500);
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
    }
        OrderSubmitVO orderSubmitVO = orderService.submitOrder(ordersSubmitDTO);
        return ResponseEntity.ok(Result.success(orderSubmitVO));
    }
```


![输入图片说明](.github/%E5%B1%8F%E5%B9%95%E6%88%AA%E5%9B%BE%202026-05-10%20161114.png)


预期结果：前几个请求进入真实业务逻辑，
RT 超过 200ms，
达到最小请求数和慢调用比例后触发熔断，
后续请求直接进入 blockHandler / fallback，
熔断窗口内不再执行真实业务



## 4.全链路测试（跑通就行）

要求：跑通用户登录—获取商店状况—浏览商品分类—下单全链路

jmeter同时压测4个接口

![输入图片说明](.github/%E5%B1%8F%E5%B9%95%E6%88%AA%E5%9B%BE%202026-05-11%20004420.png)

成功后每个接口响应数据如下图，说明能够跑通全链路
![输入图片说明](.github/%E5%B1%8F%E5%B9%95%E6%88%AA%E5%9B%BE%202026-05-11%20010143.png)


## 5.全链路测试（稳定性测试）

测试目的：验证系统在模拟真实业务场景下的端到端协同能力，确认在持续压力下，全链路各微服务不会崩溃

![输入图片说明](.github/%E5%B1%8F%E5%B9%95%E6%88%AA%E5%9B%BE%202026-05-11%20204917.png)

根据测试数据观察现象：网关层作为流量总入口，通过QPS稳定维持在30-35之间。曲线平滑，未出现剧烈抖动或断崖式下跌;
业务链路层下游三个服务的通过QPS高度同步，稳定在15-20左右,各服务“拒绝 QPS”为0，响应时间无明显的长尾延迟。





# 项目启动指南

（本项目组件都在本地安装，建议docker一键拉取镜像）  

### 后端服务启动



| 顺序 | 组件                 | 端口   | 说明                                               |
|----|--------------------|------|--------------------------------------------------|
| 1  | MySQL              | 3306 | 确保联系数据库且有原来的表                                    |
| 2  | Redis              | 6379 |                                                  |
| 3  | Nacos              | 8848 | 默认账号 nacos/nacos，控制台 http://localhost:8848/nacos |
| 4  | Sentinel Dashboard | 8090 | 控制台 http://localhost:8090                        |
| 5  | order-service      | 8083 | 订单服务                                             |
| 6  | product-service    | 8082 | 商品服务                                             |
| 7  | user-service       | 8081 | 用户服务                                             |
| 8  | sky-server         | 8080 | 管理端主服务                                           |
| 9  | gateway-service    | 88   | 网关服务                                             |

注意：1.因为不使用nacos内置的数据库，而是MySQL数据库，所以要提前创建好名为 nacos的数据库并创建12张表，具体建表语句见这个大佬的帖子：https://juejin.cn/post/7460537786577879094

![输入图片说明](.github/%E5%B1%8F%E5%B9%95%E6%88%AA%E5%9B%BE%202026-05-10%20002913.png)

2.Sentinel控制台要改原端口号，否则原端口8080会冲突（在Sentinel-Dashboard的文件夹下进入cmd窗口输入： java -Dserver.port=8090 -jar sentinel-dashboard-1.8.7.jar ）

### 前端服务启动

cd frontend\project-sky-admin-vue-ts

npm run serve

注意：原项目是把前端部署在nginx中一键启动的，所以可以把frontend\project-sky-admin-vue-ts\dist中的文件覆盖原nginx-1.20.2\html\sky下的文件

# 此项目中B,C端所有路径

![输入图片说明](.github/%E5%B1%8F%E5%B9%95%E6%88%AA%E5%9B%BE%202026-05-10%20004207.png)