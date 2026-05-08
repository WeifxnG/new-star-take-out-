package com.sky.common.api.fallback;

import static org.assertj.core.api.Assertions.assertThat;

import com.sky.common.api.result.Result;
import org.junit.jupiter.api.Test;

/**
 * Feign 降级工厂测试。
 *
 * <p>用于验证 Sentinel 触发后各客户端都能返回统一失败结果，而不是向上游抛出空指针。</p>
 */
class FeignFallbackFactoryTest {

    /**
     * 校验商品服务降级结果。
     */
    @Test
    void productFallbackShouldReturnUnifiedErrorResult() {
        ProductFeignClientFallbackFactory factory = new ProductFeignClientFallbackFactory();

        Result<?> result = factory.create(new RuntimeException("blocked")).getById(1L);

        assertThat(result.getCode()).isZero();
        assertThat(result.getMsg()).isEqualTo("商品服务暂时不可用，请稍后重试");
    }

    /**
     * 校验用户服务降级结果。
     */
    @Test
    void userFallbackShouldReturnUnifiedErrorResult() {
        UserInnerFeignClientFallbackFactory factory = new UserInnerFeignClientFallbackFactory();

        Result<?> result = factory.create(new RuntimeException("blocked")).cleanShoppingCart();

        assertThat(result.getCode()).isZero();
        assertThat(result.getMsg()).isEqualTo("用户服务暂时不可用，请稍后重试");
    }

    /**
     * 校验订单服务降级结果。
     */
    @Test
    void orderFallbackShouldReturnUnifiedErrorResult() {
        OrderFeignClientFallbackFactory factory = new OrderFeignClientFallbackFactory();

        Result<?> result = factory.create(new RuntimeException("blocked")).statistics();

        assertThat(result.getCode()).isZero();
        assertThat(result.getMsg()).isEqualTo("订单服务暂时不可用，请稍后重试");
    }

    /**
     * 校验管理端通知降级结果。
     */
    @Test
    void skyServerNotifyFallbackShouldReturnUnifiedErrorResult() {
        SkyServerNotifyFeignClientFallbackFactory factory = new SkyServerNotifyFeignClientFallbackFactory();

        Result<?> result = factory.create(new RuntimeException("blocked")).pushWebSocket(null);

        assertThat(result.getCode()).isZero();
        assertThat(result.getMsg()).isEqualTo("管理端通知服务暂时不可用，请稍后重试");
    }
}
