package com.sky.order.controller;

import com.sky.common.api.constant.HeaderConstants;
import com.sky.common.api.dto.OrderSubmitRequestDTO;
import com.sky.common.api.result.Result;
import com.sky.common.api.vo.OrderSubmitVO;
import com.sky.order.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单接口控制器。
 *
 * <p>阶段6/7通过服务层承载 Sentinel 保护与最小下单链路。</p>
 */
@RestController
@RequestMapping("/order")
public class OrderController {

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
     * 提交订单（简化版）。
     *
     * @param requestDTO 下单请求
     * @param request HTTP 请求
     * @return 下单结果
     */
    @PostMapping("/submit")
    public Result<OrderSubmitVO> submit(@Valid @RequestBody OrderSubmitRequestDTO requestDTO,
                                        HttpServletRequest request) {
        String userId = request.getHeader(HeaderConstants.X_USER_ID);
        return orderService.submitOrder(requestDTO, userId);
    }
}
