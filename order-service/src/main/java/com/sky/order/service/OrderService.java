package com.sky.order.service;

import com.sky.common.api.dto.OrderSubmitRequestDTO;
import com.sky.common.api.result.Result;
import com.sky.common.api.vo.OrderSubmitVO;

/**
 * 订单服务接口。
 */
public interface OrderService {

    /**
     * 提交订单（简化版）。
     *
     * @param requestDTO 下单请求参数
     * @param userId 当前用户ID
     * @return 下单结果
     */
    Result<OrderSubmitVO> submitOrder(OrderSubmitRequestDTO requestDTO, String userId);
}
