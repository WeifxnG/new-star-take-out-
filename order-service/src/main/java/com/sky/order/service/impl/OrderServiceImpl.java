package com.sky.order.service.impl;

import com.alibaba.csp.sentinel.Entry;
import com.alibaba.csp.sentinel.SphU;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.sky.common.api.client.ProductFeignClient;
import com.sky.common.api.dto.OrderSubmitRequestDTO;
import com.sky.common.api.dto.ProductDTO;
import com.sky.common.api.result.Result;
import com.sky.common.api.vo.OrderSubmitVO;
import com.sky.order.constant.SentinelResourceConstants;
import com.sky.order.service.OrderService;
import feign.FeignException;
import java.math.BigDecimal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 订单服务实现。
 *
 * <p>阶段6在 Feign 入口增加 Sentinel 保护与降级返回。</p>
 */
@Service
public class OrderServiceImpl implements OrderService {

    /**
     * 日志记录器。
     */
    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

    private final ProductFeignClient productFeignClient;

    /**
     * 构造方法注入。
     *
     * @param productFeignClient 商品服务Feign客户端
     */
    public OrderServiceImpl(ProductFeignClient productFeignClient) {
        this.productFeignClient = productFeignClient;
    }

    /**
     * 提交订单（简化版）。
     *
     * @param requestDTO 下单请求参数
     * @param userId 当前用户ID
     * @return 下单结果
     */
    @Override
    public Result<OrderSubmitVO> submitOrder(OrderSubmitRequestDTO requestDTO, String userId) {
        String currentUserId = (userId == null || userId.isBlank()) ? "unknown" : userId;

        try (Entry ignored = SphU.entry(SentinelResourceConstants.FEIGN_PRODUCT_QUERY_RESOURCE)) {
            Result<ProductDTO> productResult = productFeignClient.getById(requestDTO.productId());
            if (productResult == null || productResult.getCode() == null
                    || productResult.getCode() != 1 || productResult.getData() == null) {
                return Result.error("商品信息查询失败");
            }

            ProductDTO product = productResult.getData();
            BigDecimal unitPrice = product.price() == null ? BigDecimal.ZERO : product.price();
            BigDecimal totalAmount = unitPrice.multiply(BigDecimal.valueOf(requestDTO.quantity()));

            OrderSubmitVO orderSubmitVO = new OrderSubmitVO(
                    "ORD" + System.currentTimeMillis(),
                    product.name(),
                    requestDTO.quantity(),
                    totalAmount,
                    currentUserId
            );
            return Result.success(orderSubmitVO);
        } catch (BlockException ex) {
            log.warn("Sentinel限流触发, resource={}, msg={}",
                    SentinelResourceConstants.FEIGN_PRODUCT_QUERY_RESOURCE, ex.getMessage());
            return Result.error("当前请求较多，商品服务已被限流，请稍后重试");
        } catch (FeignException ex) {
            log.error("商品服务调用失败, status={}, message={}", ex.status(), ex.getMessage());
            return Result.error("商品服务暂不可用，请稍后重试");
        } catch (Exception ex) {
            log.error("订单提交失败", ex);
            return Result.error("下单失败，请稍后重试");
        }
    }
}
