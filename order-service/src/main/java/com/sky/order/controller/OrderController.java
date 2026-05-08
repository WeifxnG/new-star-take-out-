package com.sky.order.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.sky.common.api.result.Result;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.order.service.OrderService;
import com.sky.result.PageResult;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户端订单接口控制器。
 */
@RestController
@RequestMapping("/order")
public class OrderController {

     private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    private final OrderService orderService;

    /**
     * 构造方法注入。
     *
     * @param orderService 订单服务
     */
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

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
        OrderSubmitVO orderSubmitVO = orderService.submitOrder(ordersSubmitDTO);
        return ResponseEntity.ok(Result.success(orderSubmitVO));
    }

    /**
     * 用户下单接口限流兜底。
     *
     * @param ordersSubmitDTO 下单参数
     * @param ex Sentinel 阻断异常
     * @return 限流响应
     */
    public ResponseEntity<Result<OrderSubmitVO>> submitBlockHandler(OrdersSubmitDTO ordersSubmitDTO, BlockException ex) {
        log.warn("用户下单接口被 Sentinel 限流: {}", ex.getClass().getSimpleName());
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(Result.error("下单请求过于频繁，请稍后再试"));
    }

    /**
     * 订单支付。
     *
     * @param ordersPaymentDTO 支付参数
     * @return 支付结果
     * @throws Exception 支付异常
     */
    @PutMapping("/payment")
    public Result<OrderPaymentVO> payment(@RequestBody OrdersPaymentDTO ordersPaymentDTO) throws Exception {
        log.info("订单支付：{}", ordersPaymentDTO);
        OrderPaymentVO orderPaymentVO = orderService.payment(ordersPaymentDTO);
        log.info("生成预支付交易单：{}", orderPaymentVO);
        return Result.success(orderPaymentVO);
    }

    /**
     * 历史订单查询。
     *
     * @param ordersPageQueryDTO 分页参数
     * @return 分页结果
     */
    @GetMapping("/historyOrders")
    public Result<PageResult> historyOrders(OrdersPageQueryDTO ordersPageQueryDTO) {
        log.info("历史订单查询：{}", ordersPageQueryDTO);
        PageResult pageResult = orderService.pageQueryHistoryOrders(ordersPageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 查询订单详情。
     *
     * @param id 订单 ID
     * @return 订单详情
     */
    @GetMapping("/orderDetail/{id}")
    public Result<OrderVO> details(@PathVariable Long id) {
        log.info("查看订单详情，订单id为：{}", id);
        OrderVO orderVO = orderService.details(id);
        return Result.success(orderVO);
    }

    /**
     * 取消订单。
     *
     * @param id 订单 ID
     * @return 通用结果
     * @throws Exception 取消异常
     */
    @PutMapping("/cancel/{id}")
    public Result<Void> cancel(@PathVariable("id") Long id) throws Exception {
        log.info("取消订单，订单id为：{}", id);
        orderService.userCancelById(id);
        return Result.success();
    }

    /**
     * 再来一单。
     *
     * @param id 订单 ID
     * @return 通用结果
     */
    @PostMapping("/repetition/{id}")
    public Result<Void> repetition(@PathVariable Long id) {
        log.info("再来一单，订单id为：{}", id);
        orderService.repetition(id);
        return Result.success();
    }

    /**
     * 客户催单。
     *
     * @param id 订单 ID
     * @return 通用结果
     */
    @GetMapping("/reminder/{id}")
    public Result<Void> reminder(@PathVariable("id") Long id) {
        orderService.reminder(id);
        return Result.success();
    }
}
