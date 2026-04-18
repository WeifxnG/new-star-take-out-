package com.sky.order.task;

import com.sky.entity.Orders;
import com.sky.order.mapper.OrderMapper;
import java.time.LocalDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 订单服务定时任务。
 *
 * <p>负责处理超时未支付订单自动取消和长时间派送中订单自动完成。</p>
 */
@Component
@Slf4j
public class OrderTask {

    private final OrderMapper orderMapper;

    /**
     * 构造器注入。
     *
     * @param orderMapper 订单数据访问接口
     */
    public OrderTask(OrderMapper orderMapper) {
        this.orderMapper = orderMapper;
    }

    /**
     * 定时处理超时未支付订单。
     */
    @Scheduled(cron = "0 * * * * ?")
    public void processTimeoutOrder() {
        log.info("定时处理超时订单: {}", LocalDateTime.now());

        LocalDateTime threshold = LocalDateTime.now().plusMinutes(-15);
        List<Orders> ordersList = orderMapper.getByStatusAndOrderTimeLT(Orders.PENDING_PAYMENT, threshold);
        if (ordersList == null || ordersList.isEmpty()) {
            return;
        }

        for (Orders orders : ordersList) {
            orders.setStatus(Orders.CANCELLED);
            orders.setCancelReason("订单超时，自动取消");
            orders.setCancelTime(LocalDateTime.now());
            orderMapper.update(orders);
        }
    }

    /**
     * 定时处理长时间处于派送中的订单。
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void processDeliveryOrder() {
        log.info("定时处理处于派送中的订单: {}", LocalDateTime.now());

        LocalDateTime threshold = LocalDateTime.now().plusMinutes(-60);
        List<Orders> ordersList = orderMapper.getByStatusAndOrderTimeLT(Orders.DELIVERY_IN_PROGRESS, threshold);
        if (ordersList == null || ordersList.isEmpty()) {
            return;
        }

        for (Orders orders : ordersList) {
            orders.setStatus(Orders.COMPLETED);
            orderMapper.update(orders);
        }
    }
}