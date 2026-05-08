package com.sky.common.api.fallback;

import com.sky.common.api.client.UserInnerFeignClient;
import com.sky.common.api.dto.ShoppingCartItemDTO;
import com.sky.common.api.dto.UserAddressDTO;
import com.sky.common.api.result.Result;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 用户服务内部 Feign 降级工厂。
 *
 * <p>订单服务访问 user-service 内部接口失败或被 Sentinel 熔断时，通过该工厂返回统一错误响应。</p>
 */
@Slf4j
@Component
public class UserInnerFeignClientFallbackFactory implements FallbackFactory<UserInnerFeignClient> {

    private static final String ERROR_MESSAGE = "用户服务暂时不可用，请稍后重试";

    @Override
    public UserInnerFeignClient create(Throwable cause) {
        log.warn("user-service 内部接口调用降级: {}", reason(cause));
        return new UserInnerFeignClient() {
            @Override
            public Result<UserAddressDTO> getAddressById(Long id) {
                return Result.error(ERROR_MESSAGE);
            }

            @Override
            public Result<List<ShoppingCartItemDTO>> listShoppingCart() {
                return Result.error(ERROR_MESSAGE);
            }

            @Override
            public Result<Void> cleanShoppingCart() {
                return Result.error(ERROR_MESSAGE);
            }

            @Override
            public Result<Void> repetition(List<ShoppingCartItemDTO> items) {
                return Result.error(ERROR_MESSAGE);
            }

            @Override
            public Result<Void> removeInvalidItems(List<ShoppingCartItemDTO> items) {
                return Result.error(ERROR_MESSAGE);
            }
        };
    }

    private String reason(Throwable cause) {
        return cause == null ? "unknown" : cause.getClass().getSimpleName() + ": " + cause.getMessage();
    }
}
