package com.sky.common.api.fallback;

import com.sky.common.api.client.ProductFeignClient;
import com.sky.common.api.dto.ProductDTO;
import com.sky.common.api.dto.ProductDetailDTO;
import com.sky.common.api.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 商品服务 Feign 降级工厂。
 *
 * <p>订单、购物车等链路访问 product-service 失败或被 Sentinel 熔断时，通过该工厂返回统一错误响应。</p>
 */
@Slf4j
@Component
public class ProductFeignClientFallbackFactory implements FallbackFactory<ProductFeignClient> {

    private static final String ERROR_MESSAGE = "商品服务暂时不可用，请稍后重试";

    @Override
    public ProductFeignClient create(Throwable cause) {
        log.warn("product-service 调用降级: {}", reason(cause));
        return new ProductFeignClient() {
            @Override
            public Result<ProductDTO> getById(Long id) {
                return Result.error(ERROR_MESSAGE);
            }

            @Override
            public Result<ProductDetailDTO> getDishById(Long id) {
                return Result.error(ERROR_MESSAGE);
            }

            @Override
            public Result<ProductDetailDTO> getSetmealById(Long id) {
                return Result.error(ERROR_MESSAGE);
            }
        };
    }

    private String reason(Throwable cause) {
        return cause == null ? "unknown" : cause.getClass().getSimpleName() + ": " + cause.getMessage();
    }
}
