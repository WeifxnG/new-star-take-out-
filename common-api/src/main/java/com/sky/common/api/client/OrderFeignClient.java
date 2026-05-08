package com.sky.common.api.client;

import com.sky.common.api.dto.GoodsSalesDTO;
import com.sky.common.api.dto.OrderMetricsQueryDTO;
import com.sky.common.api.dto.OrdersCancelDTO;
import com.sky.common.api.dto.OrdersConfirmDTO;
import com.sky.common.api.dto.OrdersPageQueryDTO;
import com.sky.common.api.dto.OrdersRejectionDTO;
import com.sky.common.api.fallback.OrderFeignClientFallbackFactory;
import com.sky.common.api.result.Result;
import com.sky.common.api.vo.OrderStatisticsVO;
import com.sky.common.api.vo.OrderVO;
import com.sky.result.PageResult;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 订单服务远程调用客户端。
 *
 * <p>sky-server 管理端通过该客户端调用 order-service，避免本地直接依赖 OrderMapper。</p>
 */
@FeignClient(
        name = "order-service",
        contextId = "orderFeignClient",
        fallbackFactory = OrderFeignClientFallbackFactory.class
)
public interface OrderFeignClient {

    /**
     * 条件搜索订单。
     *
     * @param queryDTO 查询参数
     * @return 分页结果
     */
    @PostMapping("/order/inner/admin/conditionSearch")
    Result<PageResult> conditionSearch(@RequestBody OrdersPageQueryDTO queryDTO);

    /**
     * 统计各状态订单数量。
     *
     * @return 统计结果
     */
    @GetMapping("/order/inner/admin/statistics")
    Result<OrderStatisticsVO> statistics();

    /**
     * 查询订单详情。
     *
     * @param id 订单ID
     * @return 订单详情
     */
    @GetMapping("/order/inner/admin/details/{id}")
    Result<OrderVO> details(@PathVariable("id") Long id);

    /**
     * 接单。
     *
     * @param confirmDTO 接单参数
     * @return 通用结果
     */
    @PutMapping("/order/inner/admin/confirm")
    Result<Void> confirm(@RequestBody OrdersConfirmDTO confirmDTO);

    /**
     * 拒单。
     *
     * @param rejectionDTO 拒单参数
     * @return 通用结果
     */
    @PutMapping("/order/inner/admin/rejection")
    Result<Void> rejection(@RequestBody OrdersRejectionDTO rejectionDTO);

    /**
     * 取消订单。
     *
     * @param cancelDTO 取消参数
     * @return 通用结果
     */
    @PutMapping("/order/inner/admin/cancel")
    Result<Void> cancel(@RequestBody OrdersCancelDTO cancelDTO);

    /**
     * 派送订单。
     *
     * @param id 订单ID
     * @return 通用结果
     */
    @PutMapping("/order/inner/admin/delivery/{id}")
    Result<Void> delivery(@PathVariable("id") Long id);

    /**
     * 完成订单。
     *
     * @param id 订单ID
     * @return 通用结果
     */
    @PutMapping("/order/inner/admin/complete/{id}")
    Result<Void> complete(@PathVariable("id") Long id);

    /**
     * 统计符合条件的订单数量。
     *
     * @param queryDTO 查询条件
     * @return 数量
     */
    @PostMapping("/order/inner/metrics/count")
    Result<Integer> countByCondition(@RequestBody OrderMetricsQueryDTO queryDTO);

    /**
     * 汇总符合条件的订单金额。
     *
     * @param queryDTO 查询条件
     * @return 营业额
     */
    @PostMapping("/order/inner/metrics/sum")
    Result<Double> sumByCondition(@RequestBody OrderMetricsQueryDTO queryDTO);

    /**
     * 根据状态统计订单数量。
     *
     * @param status 订单状态
     * @return 数量
     */
    @GetMapping("/order/inner/metrics/countStatus/{status}")
    Result<Integer> countByStatus(@PathVariable("status") Integer status);

    /**
     * 销量 TOP10。
     *
     * @param queryDTO 查询条件
     * @return TOP10 列表
     */
    @PostMapping("/order/inner/metrics/salesTop10")
    Result<List<GoodsSalesDTO>> getSalesTop10(@RequestBody OrderMetricsQueryDTO queryDTO);
}
