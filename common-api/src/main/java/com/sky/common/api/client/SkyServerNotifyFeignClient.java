package com.sky.common.api.client;

import com.sky.common.api.dto.WebSocketPushDTO;
import com.sky.common.api.fallback.SkyServerNotifyFeignClientFallbackFactory;
import com.sky.common.api.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * sky-server 通知委托客户端。
 *
 * <p>order-service 通过该客户端委托 sky-server 进行 WebSocket 推送。</p>
 */
@FeignClient(
        name = "sky-server",
        contextId = "skyServerNotifyFeignClient",
        fallbackFactory = SkyServerNotifyFeignClientFallbackFactory.class
)
public interface SkyServerNotifyFeignClient {

    /**
     * 委托 sky-server 推送后台 WebSocket 消息。
     *
     * @param pushDTO 推送内容
     * @return 通用结果
     */
    @PostMapping("/internal/websocket/push")
    Result<Void> pushWebSocket(@RequestBody WebSocketPushDTO pushDTO);
}
