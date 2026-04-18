package com.sky.order.service;

import com.sky.common.api.dto.OrderMetricsQueryDTO;
import com.sky.common.api.dto.WebSocketPushDTO;
import com.sky.dto.GoodsSalesDTO;
import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersConfirmDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersRejectionDTO;
import com.sky.result.PageResult;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderVO;
import java.util.List;

/**
 * 订单管理聚合服务。
 *
 * <p>用于承载管理端订单查询操作、统计查询、支付回调状态更新以及 WebSocket 推送委托。</p>
 */
public interface OrderManagementService {

    /**
     * 条件分页搜索订单。
     *
     * @param queryDTO 查询参数
     * @return 分页结果
     */
    PageResult conditionSearch(OrdersPageQueryDTO queryDTO);

    /**
     * 统计各状态订单数量。
     *
     * @return 统计结果
     */
    OrderStatisticsVO statistics();

    /**
     * 查询订单详情。
     *
     * @param id 订单ID
     * @return 订单详情
     */
    OrderVO details(Long id);

    /**
     * 接单。
     *
     * @param confirmDTO 接单参数
     */
    void confirm(OrdersConfirmDTO confirmDTO);

    /**
     * 拒单。
     *
     * @param rejectionDTO 拒单参数
     */
    void rejection(OrdersRejectionDTO rejectionDTO);

    /**
     * 取消订单。
     *
     * @param cancelDTO 取消参数
     */
    void cancel(OrdersCancelDTO cancelDTO);

    /**
     * 派送订单。
     *
     * @param id 订单ID
     */
    void delivery(Long id);

    /**
     * 完成订单。
     *
     * @param id 订单ID
     */
    void complete(Long id);

    /**
     * 按条件统计订单数量。
     *
     * @param queryDTO 查询条件
     * @return 订单数
     */
    Integer countByCondition(OrderMetricsQueryDTO queryDTO);

    /**
     * 按条件汇总订单金额。
     *
     * @param queryDTO 查询条件
     * @return 营业额
     */
    Double sumByCondition(OrderMetricsQueryDTO queryDTO);

    /**
     * 根据状态统计订单数量。
     *
     * @param status 订单状态
     * @return 数量
     */
    Integer countByStatus(Integer status);

    /**
     * 查询销量 TOP10。
     *
     * @param queryDTO 查询条件
     * @return 销量列表
     */
    List<GoodsSalesDTO> getSalesTop10(OrderMetricsQueryDTO queryDTO);

    /**
     * 支付成功回调后的订单状态更新。
     *
     * @param outTradeNo 商户订单号
     */
    void paySuccess(String outTradeNo);

    /**
     * 委托 sky-server 推送 WebSocket 消息。
     *
     * @param pushDTO 推送内容
     */
    void relayWebSocket(WebSocketPushDTO pushDTO);
}
