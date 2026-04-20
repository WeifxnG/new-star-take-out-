package com.sky.service;

import com.sky.common.api.dto.OrdersCancelDTO;
import com.sky.common.api.dto.OrdersConfirmDTO;
import com.sky.common.api.dto.OrdersPageQueryDTO;
import com.sky.common.api.dto.OrdersRejectionDTO;
import com.sky.common.api.vo.OrderStatisticsVO;
import com.sky.common.api.vo.OrderVO;
import com.sky.result.PageResult;

/**
 * 管理端订单服务（兼容层）。
 *
 * <p>用于将 sky-server 管理端订单能力委托到 order-service。</p>
 */
public interface AdminOrderService {

    /**
     * 条件搜索订单。
     *
     * @param queryDTO 查询条件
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
}
