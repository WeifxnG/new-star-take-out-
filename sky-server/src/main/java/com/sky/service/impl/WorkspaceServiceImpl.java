package com.sky.service.impl;

import com.sky.common.api.client.OrderFeignClient;
import com.sky.common.api.dto.OrderMetricsQueryDTO;
import com.sky.common.api.result.Result;
import com.sky.constant.StatusConstant;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.WorkspaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class WorkspaceServiceImpl implements WorkspaceService {

    private static final int ORDER_STATUS_TO_BE_CONFIRMED = 2;
    private static final int ORDER_STATUS_CONFIRMED = 3;
    private static final int ORDER_STATUS_COMPLETED = 5;
    private static final int ORDER_STATUS_CANCELLED = 6;

    @Autowired
    private OrderFeignClient orderFeignClient;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetmealMapper setmealMapper;

    /**
     * 根据时间段统计营业数据
     * @param begin
     * @param end
     * @return
     */
    public BusinessDataVO getBusinessData(LocalDateTime begin, LocalDateTime end) {
        /**
         * 营业额：当日已完成订单的总金额
         * 有效订单：当日已完成订单的数量
         * 订单完成率：有效订单数 / 总订单数
         * 平均客单价：营业额 / 有效订单数
         * 新增用户：当日新增用户的数量
         */

        //查询总订单数
        Integer totalOrderCount = countOrders(begin, end, null);

        //营业额
        Double turnover = sumOrders(begin, end, ORDER_STATUS_COMPLETED);
        turnover = turnover == null? 0.0 : turnover;

        //有效订单数
        Integer validOrderCount = countOrders(begin, end, ORDER_STATUS_COMPLETED);

        Double unitPrice = 0.0;

        Double orderCompletionRate = 0.0;
        if(totalOrderCount != 0 && validOrderCount != 0){
            //订单完成率
            orderCompletionRate = validOrderCount.doubleValue() / totalOrderCount;
            //平均客单价
            unitPrice = turnover / validOrderCount;
        }

        //新增用户数
        Map map = new HashMap();
        map.put("begin",begin);
        map.put("end",end);
        Integer newUsers = userMapper.countByMap(map);

        return BusinessDataVO.builder()
                .turnover(turnover)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .unitPrice(unitPrice)
                .newUsers(newUsers)
                .build();
    }


    /**
     * 查询订单管理数据
     *
     * @return
     */
    public OrderOverViewVO getOrderOverView() {
        LocalDateTime beginTime = LocalDateTime.now().with(LocalTime.MIN);

        //待接单
        Integer waitingOrders = countOrders(beginTime, null, ORDER_STATUS_TO_BE_CONFIRMED);

        //待派送
        Integer deliveredOrders = countOrders(beginTime, null, ORDER_STATUS_CONFIRMED);

        //已完成
        Integer completedOrders = countOrders(beginTime, null, ORDER_STATUS_COMPLETED);

        //已取消
        Integer cancelledOrders = countOrders(beginTime, null, ORDER_STATUS_CANCELLED);

        //全部订单
        Integer allOrders = countOrders(beginTime, null, null);

        return OrderOverViewVO.builder()
                .waitingOrders(waitingOrders)
                .deliveredOrders(deliveredOrders)
                .completedOrders(completedOrders)
                .cancelledOrders(cancelledOrders)
                .allOrders(allOrders)
                .build();
    }

    /**
     * 委托 order-service 统计订单数量。
     *
     * @param begin 开始时间
     * @param end 结束时间
     * @param status 状态
     * @return 订单数量
     */
    private Integer countOrders(LocalDateTime begin, LocalDateTime end, Integer status) {
        OrderMetricsQueryDTO queryDTO = new OrderMetricsQueryDTO();
        queryDTO.setBegin(begin);
        queryDTO.setEnd(end);
        queryDTO.setStatus(status);
        Integer count = requireData(orderFeignClient.countByCondition(queryDTO), "统计订单数量");
        return count == null ? 0 : count;
    }

    /**
     * 委托 order-service 汇总订单金额。
     *
     * @param begin 开始时间
     * @param end 结束时间
     * @param status 状态
     * @return 营业额
     */
    private Double sumOrders(LocalDateTime begin, LocalDateTime end, Integer status) {
        OrderMetricsQueryDTO queryDTO = new OrderMetricsQueryDTO();
        queryDTO.setBegin(begin);
        queryDTO.setEnd(end);
        queryDTO.setStatus(status);
        Double amount = requireData(orderFeignClient.sumByCondition(queryDTO), "汇总订单金额");
        return amount == null ? 0.0 : amount;
    }

    /**
     * 统一校验 Feign 返回结果。
     *
     * @param result 远程结果
     * @param action 操作描述
     * @param <T> 数据类型
     * @return 结果数据
     */
    private <T> T requireData(Result<T> result, String action) {
        if (result == null || result.getCode() == null || result.getCode() != 1) {
            String message = result == null ? "远程服务无响应" : result.getMsg();
            throw new IllegalStateException(action + "失败: " + message);
        }
        return result.getData();
    }

    /**
     * 查询菜品总览
     *
     * @return
     */
    public DishOverViewVO getDishOverView() {
        Map map = new HashMap();
        map.put("status", StatusConstant.ENABLE);
        Integer sold = dishMapper.countByMap(map);

        map.put("status", StatusConstant.DISABLE);
        Integer discontinued = dishMapper.countByMap(map);

        return DishOverViewVO.builder()
                .sold(sold)
                .discontinued(discontinued)
                .build();
    }

    /**
     * 查询套餐总览
     *
     * @return
     */
    public SetmealOverViewVO getSetmealOverView() {
        Map map = new HashMap();
        map.put("status", StatusConstant.ENABLE);
        Integer sold = setmealMapper.countByMap(map);

        map.put("status", StatusConstant.DISABLE);
        Integer discontinued = setmealMapper.countByMap(map);

        return SetmealOverViewVO.builder()
                .sold(sold)
                .discontinued(discontinued)
                .build();
    }
}
