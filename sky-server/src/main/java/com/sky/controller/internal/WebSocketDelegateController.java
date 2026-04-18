package com.sky.controller.internal;

import com.alibaba.fastjson.JSON;
import com.sky.common.api.dto.WebSocketPushDTO;
import com.sky.result.Result;
import com.sky.websocket.WebSocketServer;
import java.util.HashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * sky-server 内部消息委托接口。
 *
 * <p>order-service 通过 Feign 调用此接口，复用 sky-server 现有 WebSocketServer 向后台推送消息。</p>
 */
@RestController
@RequestMapping("/internal/websocket")
public class WebSocketDelegateController {

    private final WebSocketServer webSocketServer;

    /**
     * 构造器注入。
     *
     * @param webSocketServer WebSocket 服务
     */
    public WebSocketDelegateController(WebSocketServer webSocketServer) {
        this.webSocketServer = webSocketServer;
    }

    /**
     * 推送后台消息。
     *
     * @param pushDTO 推送参数
     * @return 通用结果
     */
    @PostMapping("/push")
    public Result push(@RequestBody WebSocketPushDTO pushDTO) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("type", pushDTO.getType());
        payload.put("orderId", pushDTO.getOrderId());
        payload.put("content", pushDTO.getContent());
        webSocketServer.sendToAllClient(JSON.toJSONString(payload));
        return Result.success();
    }
}
