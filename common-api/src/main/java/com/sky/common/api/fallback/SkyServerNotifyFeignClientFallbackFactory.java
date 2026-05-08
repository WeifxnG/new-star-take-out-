package com.sky.common.api.fallback;

import com.sky.common.api.client.SkyServerNotifyFeignClient;
import com.sky.common.api.dto.WebSocketPushDTO;
import com.sky.common.api.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * sky-server 通知客户端降级工厂。
 *
 * <p>订单服务委托后台 WebSocket 推送失败或被 Sentinel 熔断时，通过该工厂避免异常扩散。</p>
 */
@Slf4j
@Component
public class SkyServerNotifyFeignClientFallbackFactory implements FallbackFactory<SkyServerNotifyFeignClient> {

    private static final String ERROR_MESSAGE = "管理端通知服务暂时不可用，请稍后重试";

    @Override
    public SkyServerNotifyFeignClient create(Throwable cause) {
        log.warn("sky-server 通知调用降级: {}", reason(cause));
        return new SkyServerNotifyFeignClient() {
            @Override
            public Result<Void> pushWebSocket(WebSocketPushDTO pushDTO) {
                return Result.error(ERROR_MESSAGE);
            }
        };
    }

    private String reason(Throwable cause) {
        return cause == null ? "unknown" : cause.getClass().getSimpleName() + ": " + cause.getMessage();
    }
}
