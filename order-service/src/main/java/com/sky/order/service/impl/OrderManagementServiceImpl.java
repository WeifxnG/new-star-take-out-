package com.sky.order.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.common.api.client.SkyServerNotifyFeignClient;
import com.sky.common.api.dto.OrderMetricsQueryDTO;
import com.sky.common.api.dto.WebSocketPushDTO;
import com.sky.common.api.result.Result;
import com.sky.constant.MessageConstant;
import com.sky.dto.GoodsSalesDTO;
import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersConfirmDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersRejectionDTO;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.exception.OrderBusinessException;
import com.sky.order.mapper.OrderDetailMapper;
import com.sky.order.mapper.OrderMapper;
import com.sky.order.service.OrderManagementService;
import com.sky.result.PageResult;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderVO;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

/**
 * 订单管理聚合服务实现。
 */
@Service
public class OrderManagementServiceImpl implements OrderManagementService {

    private final OrderMapper orderMapper;
    private final OrderDetailMapper orderDetailMapper;
    private final SkyServerNotifyFeignClient skyServerNotifyFeignClient;

    /**
     * 构造器注入。
     *
     * @param orderMapper 订单 Mapper
     * @param orderDetailMapper 订单明细 Mapper
     * @param skyServerNotifyFeignClient WebSocket 委托客户端
     */
    public OrderManagementServiceImpl(OrderMapper orderMapper,
                                      OrderDetailMapper orderDetailMapper,
                                      SkyServerNotifyFeignClient skyServerNotifyFeignClient) {
        this.orderMapper = orderMapper;
        this.orderDetailMapper = orderDetailMapper;
        this.skyServerNotifyFeignClient = skyServerNotifyFeignClient;
    }

    @Override
    public PageResult conditionSearch(OrdersPageQueryDTO queryDTO) {
        queryDTO = normalizeConditionQuery(queryDTO);
        PageHelper.startPage(queryDTO.getPage(), queryDTO.getPageSize());
        Page<Orders> page = orderMapper.pageQuery(queryDTO);
        List<OrderVO> orderVOList = getOrderVOList(page);
        return new PageResult(page.getTotal(), orderVOList);
    }

    /**
     * 标准化订单条件查询参数，确保分页与时间区间有效。
     *
     * @param queryDTO 原始参数
     * @return 标准化后的参数
     */
    private OrdersPageQueryDTO normalizeConditionQuery(OrdersPageQueryDTO queryDTO) {
        OrdersPageQueryDTO safeQuery = queryDTO == null ? new OrdersPageQueryDTO() : queryDTO;
        if (safeQuery.getPage() <= 0) {
            safeQuery.setPage(1);
        }
        if (safeQuery.getPageSize() <= 0) {
            safeQuery.setPageSize(10);
        }
        if (safeQuery.getBeginTime() != null
                && safeQuery.getEndTime() != null
                && safeQuery.getBeginTime().isAfter(safeQuery.getEndTime())) {
            LocalDateTime beginTime = safeQuery.getBeginTime();
            safeQuery.setBeginTime(safeQuery.getEndTime());
            safeQuery.setEndTime(beginTime);
        }
        return safeQuery;
    }

    @Override
    public OrderStatisticsVO statistics() {
        Integer toBeConfirmed = orderMapper.countStatus(Orders.TO_BE_CONFIRMED);
        Integer confirmed = orderMapper.countStatus(Orders.CONFIRMED);
        Integer deliveryInProgress = orderMapper.countStatus(Orders.DELIVERY_IN_PROGRESS);

        OrderStatisticsVO orderStatisticsVO = new OrderStatisticsVO();
        orderStatisticsVO.setToBeConfirmed(toBeConfirmed);
        orderStatisticsVO.setConfirmed(confirmed);
        orderStatisticsVO.setDeliveryInProgress(deliveryInProgress);
        return orderStatisticsVO;
    }

    @Override
    public OrderVO details(Long id) {
        Orders orders = orderMapper.getById(id);
        if (orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        List<OrderDetail> orderDetailList = orderDetailMapper.listByOrderId(id);
        OrderVO orderVO = new OrderVO();
        BeanUtils.copyProperties(orders, orderVO);
        orderVO.setOrderDetailList(orderDetailList);
        return orderVO;
    }

    @Override
    public void confirm(OrdersConfirmDTO confirmDTO) {
        Orders orders = new Orders();
        orders.setId(confirmDTO.getId());
        orders.setStatus(Orders.CONFIRMED);
        orderMapper.update(orders);
    }

    @Override
    public void rejection(OrdersRejectionDTO rejectionDTO) {
        Orders ordersDB = orderMapper.getById(rejectionDTO.getId());
        if (ordersDB == null || !ordersDB.getStatus().equals(Orders.TO_BE_CONFIRMED)) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        Orders orders = new Orders();
        orders.setId(ordersDB.getId());
        orders.setStatus(Orders.CANCELLED);
        orders.setRejectionReason(rejectionDTO.getRejectionReason());
        orders.setCancelTime(LocalDateTime.now());
        orderMapper.update(orders);
    }

    @Override
    public void cancel(OrdersCancelDTO cancelDTO) {
        Orders ordersDB = orderMapper.getById(cancelDTO.getId());
        if (ordersDB == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        Orders orders = new Orders();
        orders.setId(ordersDB.getId());
        orders.setStatus(Orders.CANCELLED);
        orders.setCancelReason(cancelDTO.getCancelReason());
        orders.setCancelTime(LocalDateTime.now());
        orderMapper.update(orders);
    }

    @Override
    public void delivery(Long id) {
        Orders ordersDB = orderMapper.getById(id);
        if (ordersDB == null || !ordersDB.getStatus().equals(Orders.CONFIRMED)) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        Orders orders = new Orders();
        orders.setId(ordersDB.getId());
        orders.setStatus(Orders.DELIVERY_IN_PROGRESS);
        orderMapper.update(orders);
    }

    @Override
    public void complete(Long id) {
        Orders ordersDB = orderMapper.getById(id);
        if (ordersDB == null || !ordersDB.getStatus().equals(Orders.DELIVERY_IN_PROGRESS)) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        Orders orders = new Orders();
        orders.setId(ordersDB.getId());
        orders.setStatus(Orders.COMPLETED);
        orders.setDeliveryTime(LocalDateTime.now());
        orderMapper.update(orders);
    }

    @Override
    public Integer countByCondition(OrderMetricsQueryDTO queryDTO) {
        return orderMapper.countByMap(toConditionMap(queryDTO));
    }

    @Override
    public Double sumByCondition(OrderMetricsQueryDTO queryDTO) {
        return orderMapper.sumByMap(toConditionMap(queryDTO));
    }

    @Override
    public Integer countByStatus(Integer status) {
        return orderMapper.countStatus(status);
    }

    @Override
    public List<GoodsSalesDTO> getSalesTop10(OrderMetricsQueryDTO queryDTO) {
        Map<String, Object> map = new HashMap<>();
        map.put("begin", queryDTO.getBegin());
        map.put("end", queryDTO.getEnd());
        return orderMapper.getSalesTop10(map);
    }

    @Override
    public void paySuccess(String outTradeNo) {
        Orders ordersDB = orderMapper.getByNumber(outTradeNo);
        if (ordersDB == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        Orders orders = Orders.builder()
                .id(ordersDB.getId())
                .status(Orders.TO_BE_CONFIRMED)
                .payStatus(Orders.PAID)
                .checkoutTime(LocalDateTime.now())
                .build();

        orderMapper.update(orders);
    }

    @Override
    public void relayWebSocket(WebSocketPushDTO pushDTO) {
        Result<Void> result = skyServerNotifyFeignClient.pushWebSocket(pushDTO);
        if (result == null || result.getCode() == null || result.getCode() != 1) {
            throw new OrderBusinessException("WebSocket 推送委托失败");
        }
    }

    /**
     * 将统计查询参数转换为 Mapper 查询参数。
     *
     * @param queryDTO 查询参数
     * @return 条件 map
     */
    private Map<String, Object> toConditionMap(OrderMetricsQueryDTO queryDTO) {
        Map<String, Object> map = new HashMap<>();
        if (queryDTO != null) {
            map.put("begin", queryDTO.getBegin());
            map.put("end", queryDTO.getEnd());
            map.put("status", queryDTO.getStatus());
        }
        return map;
    }

    /**
     * 将订单列表转换为管理端展示 VO。
     *
     * @param page 分页数据
     * @return VO 列表
     */
    private List<OrderVO> getOrderVOList(Page<Orders> page) {
        List<OrderVO> orderVOList = new ArrayList<>();
        List<Orders> ordersList = page.getResult();
        if (!CollectionUtils.isEmpty(ordersList)) {
            for (Orders orders : ordersList) {
                OrderVO orderVO = new OrderVO();
                BeanUtils.copyProperties(orders, orderVO);
                orderVO.setOrderDishes(getOrderDishesStr(orders));
                orderVOList.add(orderVO);
            }
        }
        return orderVOList;
    }

    /**
     * 根据订单明细拼接订单菜品字符串。
     *
     * @param orders 订单
     * @return 菜品字符串
     */
    private String getOrderDishesStr(Orders orders) {
        List<OrderDetail> orderDetailList = orderDetailMapper.listByOrderId(orders.getId());
        List<String> orderDishList = orderDetailList.stream()
                .map(detail -> detail.getName() + "*" + detail.getNumber() + ";")
                .collect(Collectors.toList());
        return String.join("", orderDishList);
    }
}
