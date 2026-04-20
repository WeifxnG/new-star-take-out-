package com.sky.service.impl;

import com.sky.common.api.client.OrderFeignClient;
import com.sky.common.api.dto.OrdersCancelDTO;
import com.sky.common.api.dto.OrdersConfirmDTO;
import com.sky.common.api.dto.OrdersPageQueryDTO;
import com.sky.common.api.dto.OrdersRejectionDTO;
import com.sky.common.api.result.Result;
import com.sky.common.api.vo.OrderStatisticsVO;
import com.sky.common.api.vo.OrderVO;
import com.sky.result.PageResult;
import com.sky.service.AdminOrderService;
import org.springframework.stereotype.Service;

/**
 * 管理端订单服务实现（Feign 代理）。
 */
@Service
public class AdminOrderServiceImpl implements AdminOrderService {

    private final OrderFeignClient orderFeignClient;

    /**
     * 构造器注入。
     *
     * @param orderFeignClient 订单 Feign 客户端
     */
    public AdminOrderServiceImpl(OrderFeignClient orderFeignClient) {
        this.orderFeignClient = orderFeignClient;
    }

    @Override
    public PageResult conditionSearch(OrdersPageQueryDTO queryDTO) {
        return requireData(orderFeignClient.conditionSearch(queryDTO), "订单条件搜索");
    }

    @Override
    public OrderStatisticsVO statistics() {
        return requireData(orderFeignClient.statistics(), "订单统计");
    }

    @Override
    public OrderVO details(Long id) {
        return requireData(orderFeignClient.details(id), "订单详情");
    }

    @Override
    public void confirm(OrdersConfirmDTO confirmDTO) {
        requireSuccess(orderFeignClient.confirm(confirmDTO), "接单");
    }

    @Override
    public void rejection(OrdersRejectionDTO rejectionDTO) {
        requireSuccess(orderFeignClient.rejection(rejectionDTO), "拒单");
    }

    @Override
    public void cancel(OrdersCancelDTO cancelDTO) {
        requireSuccess(orderFeignClient.cancel(cancelDTO), "取消订单");
    }

    @Override
    public void delivery(Long id) {
        requireSuccess(orderFeignClient.delivery(id), "派送订单");
    }

    @Override
    public void complete(Long id) {
        requireSuccess(orderFeignClient.complete(id), "完成订单");
    }

    /**
     * 校验远程调用成功并返回数据。
     *
     * @param result Feign 返回
     * @param action 操作描述
     * @param <T> 数据类型
     * @return 返回数据
     */
    private <T> T requireData(Result<T> result, String action) {
        if (result == null || result.getCode() == null || result.getCode() != 1) {
            String message = result == null ? "远程服务无响应" : result.getMsg();
            throw new IllegalStateException(action + "失败: " + message);
        }
        return result.getData();
    }

    /**
     * 校验远程调用成功。
     *
     * @param result Feign 返回
     * @param action 操作描述
     */
    private void requireSuccess(Result<?> result, String action) {
        if (result == null || result.getCode() == null || result.getCode() != 1) {
            String message = result == null ? "远程服务无响应" : result.getMsg();
            throw new IllegalStateException(action + "失败: " + message);
        }
    }
}
