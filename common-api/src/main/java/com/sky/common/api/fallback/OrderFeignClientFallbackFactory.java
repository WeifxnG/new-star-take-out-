package com.sky.common.api.fallback;

import com.sky.common.api.client.OrderFeignClient;
import com.sky.common.api.dto.GoodsSalesDTO;
import com.sky.common.api.dto.OrderMetricsQueryDTO;
import com.sky.common.api.dto.OrdersCancelDTO;
import com.sky.common.api.dto.OrdersConfirmDTO;
import com.sky.common.api.dto.OrdersPageQueryDTO;
import com.sky.common.api.dto.OrdersRejectionDTO;
import com.sky.common.api.result.Result;
import com.sky.common.api.vo.OrderStatisticsVO;
import com.sky.common.api.vo.OrderVO;
import com.sky.result.PageResult;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 订单服务 Feign 降级工厂。
 *
 * <p>当 sky-server 等调用方访问 order-service 失败或被 Sentinel 熔断时，返回统一错误响应。</p>
 */
@Slf4j
@Component
public class OrderFeignClientFallbackFactory implements FallbackFactory<OrderFeignClient> {

    private static final String ERROR_MESSAGE = "订单服务暂时不可用，请稍后重试";

    @Override
    public OrderFeignClient create(Throwable cause) {
        log.warn("order-service 调用降级: {}", reason(cause));
        return new OrderFeignClient() {
            @Override
            public Result<PageResult> conditionSearch(OrdersPageQueryDTO queryDTO) {
                return Result.error(ERROR_MESSAGE);
            }

            @Override
            public Result<OrderStatisticsVO> statistics() {
                return Result.error(ERROR_MESSAGE);
            }

            @Override
            public Result<OrderVO> details(Long id) {
                return Result.error(ERROR_MESSAGE);
            }

            @Override
            public Result<Void> confirm(OrdersConfirmDTO confirmDTO) {
                return Result.error(ERROR_MESSAGE);
            }

            @Override
            public Result<Void> rejection(OrdersRejectionDTO rejectionDTO) {
                return Result.error(ERROR_MESSAGE);
            }

            @Override
            public Result<Void> cancel(OrdersCancelDTO cancelDTO) {
                return Result.error(ERROR_MESSAGE);
            }

            @Override
            public Result<Void> delivery(Long id) {
                return Result.error(ERROR_MESSAGE);
            }

            @Override
            public Result<Void> complete(Long id) {
                return Result.error(ERROR_MESSAGE);
            }

            @Override
            public Result<Integer> countByCondition(OrderMetricsQueryDTO queryDTO) {
                return Result.error(ERROR_MESSAGE);
            }

            @Override
            public Result<Double> sumByCondition(OrderMetricsQueryDTO queryDTO) {
                return Result.error(ERROR_MESSAGE);
            }

            @Override
            public Result<Integer> countByStatus(Integer status) {
                return Result.error(ERROR_MESSAGE);
            }

            @Override
            public Result<List<GoodsSalesDTO>> getSalesTop10(OrderMetricsQueryDTO queryDTO) {
                return Result.error(ERROR_MESSAGE);
            }
        };
    }

    private String reason(Throwable cause) {
        return cause == null ? "unknown" : cause.getClass().getSimpleName() + ": " + cause.getMessage();
    }
}
