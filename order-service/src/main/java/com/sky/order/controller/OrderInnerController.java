package com.sky.order.controller;

import com.sky.common.api.dto.OrderMetricsQueryDTO;
import com.sky.common.api.dto.WebSocketPushDTO;
import com.sky.common.api.result.Result;
import com.sky.dto.GoodsSalesDTO;
import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersConfirmDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersRejectionDTO;
import com.sky.order.service.OrderManagementService;
import com.sky.result.PageResult;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderVO;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单内部接口控制器。
 *
 * <p>提供给 sky-server 管理端与报表模块调用，不直接暴露给前端。</p>
 */
@RestController
@RequestMapping("/order/inner")
public class OrderInnerController {

    private final OrderManagementService orderManagementService;

    /**
     * 构造器注入。
     *
     * @param orderManagementService 订单管理服务
     */
    public OrderInnerController(OrderManagementService orderManagementService) {
        this.orderManagementService = orderManagementService;
    }

    /**
     * 条件分页搜索订单。
     *
     * @param queryDTO 查询参数
     * @return 分页结果
     */
    @PostMapping("/admin/conditionSearch")
    public Result<PageResult> conditionSearch(@RequestBody OrdersPageQueryDTO queryDTO) {
        return Result.success(orderManagementService.conditionSearch(queryDTO));
    }

    /**
     * 统计各状态订单数量。
     *
     * @return 统计结果
     */
    @GetMapping("/admin/statistics")
    public Result<OrderStatisticsVO> statistics() {
        return Result.success(orderManagementService.statistics());
    }

    /**
     * 查询订单详情。
     *
     * @param id 订单ID
     * @return 订单详情
     */
    @GetMapping("/admin/details/{id}")
    public Result<OrderVO> details(@PathVariable("id") Long id) {
        return Result.success(orderManagementService.details(id));
    }

    /**
     * 接单。
     *
     * @param confirmDTO 接单参数
     * @return 通用结果
     */
    @PutMapping("/admin/confirm")
    public Result<Void> confirm(@RequestBody OrdersConfirmDTO confirmDTO) {
        orderManagementService.confirm(confirmDTO);
        return Result.success();
    }

    /**
     * 拒单。
     *
     * @param rejectionDTO 拒单参数
     * @return 通用结果
     */
    @PutMapping("/admin/rejection")
    public Result<Void> rejection(@RequestBody OrdersRejectionDTO rejectionDTO) {
        orderManagementService.rejection(rejectionDTO);
        return Result.success();
    }

    /**
     * 取消订单。
     *
     * @param cancelDTO 取消参数
     * @return 通用结果
     */
    @PutMapping("/admin/cancel")
    public Result<Void> cancel(@RequestBody OrdersCancelDTO cancelDTO) {
        orderManagementService.cancel(cancelDTO);
        return Result.success();
    }

    /**
     * 派送订单。
     *
     * @param id 订单ID
     * @return 通用结果
     */
    @PutMapping("/admin/delivery/{id}")
    public Result<Void> delivery(@PathVariable("id") Long id) {
        orderManagementService.delivery(id);
        return Result.success();
    }

    /**
     * 完成订单。
     *
     * @param id 订单ID
     * @return 通用结果
     */
    @PutMapping("/admin/complete/{id}")
    public Result<Void> complete(@PathVariable("id") Long id) {
        orderManagementService.complete(id);
        return Result.success();
    }

    /**
     * 按条件统计订单数量。
     *
     * @param queryDTO 查询条件
     * @return 订单数
     */
    @PostMapping("/metrics/count")
    public Result<Integer> countByCondition(@RequestBody OrderMetricsQueryDTO queryDTO) {
        return Result.success(orderManagementService.countByCondition(queryDTO));
    }

    /**
     * 按条件汇总订单金额。
     *
     * @param queryDTO 查询条件
     * @return 金额
     */
    @PostMapping("/metrics/sum")
    public Result<Double> sumByCondition(@RequestBody OrderMetricsQueryDTO queryDTO) {
        return Result.success(orderManagementService.sumByCondition(queryDTO));
    }

    /**
     * 按状态统计订单数量。
     *
     * @param status 订单状态
     * @return 订单数
     */
    @GetMapping("/metrics/countStatus/{status}")
    public Result<Integer> countByStatus(@PathVariable("status") Integer status) {
        return Result.success(orderManagementService.countByStatus(status));
    }

    /**
     * 查询销量 TOP10。
     *
     * @param queryDTO 查询条件
     * @return TOP10 结果
     */
    @PostMapping("/metrics/salesTop10")
    public Result<List<GoodsSalesDTO>> salesTop10(@RequestBody OrderMetricsQueryDTO queryDTO) {
        return Result.success(orderManagementService.getSalesTop10(queryDTO));
    }

    /**
     * 通过 Feign 委托 sky-server 进行 WebSocket 推送。
     *
     * @param pushDTO 推送内容
     * @return 通用结果
     */
    @PostMapping("/notify/websocket")
    public Result<Void> relayWebSocket(@RequestBody WebSocketPushDTO pushDTO) {
        orderManagementService.relayWebSocket(pushDTO);
        return Result.success();
    }
}
