package com.sky.order.service;

import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.result.PageResult;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;

/**
 * 订单服务接口。
 */
public interface OrderService {

    /**
     * 用户下单。
     *
     * @param ordersSubmitDTO 下单参数
     * @return 下单结果
     */
    OrderSubmitVO submitOrder(OrdersSubmitDTO ordersSubmitDTO);

    /**
     * 订单支付。
     *
     * @param ordersPaymentDTO 支付参数
     * @return 支付结果
     * @throws Exception 支付异常
     */
    OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) throws Exception;

    /**
     * 支付成功后修改订单状态。
     *
     * @param outTradeNo 商户订单号
     */
    void paySuccess(String outTradeNo);

    /**
     * 查询历史订单。
     *
     * @param ordersPageQueryDTO 分页参数
     * @return 分页结果
     */
    PageResult pageQueryHistoryOrders(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 查询订单详情。
     *
     * @param id 订单 ID
     * @return 订单详情
     */
    OrderVO details(Long id);

    /**
     * 用户取消订单。
     *
     * @param id 订单 ID
     * @throws Exception 取消异常
     */
    void userCancelById(Long id) throws Exception;

    /**
     * 再来一单。
     *
     * @param id 订单 ID
     */
    void repetition(Long id);

    /**
     * 客户催单。
     *
     * @param id 订单 ID
     */
    void reminder(Long id);
}
