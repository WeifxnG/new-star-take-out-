package com.sky.common.api.dto;

import java.io.Serializable;

/**
 * WebSocket 推送请求。
 *
 * <p>由订单服务通过 Feign 委托给 sky-server 推送后台消息。</p>
 */
public class WebSocketPushDTO implements Serializable {

    /**
     * 消息类型：1 来单提醒，2 催单。
     */
    private Integer type;

    /**
     * 关联订单ID。
     */
    private Long orderId;

    /**
     * 推送消息内容。
     */
    private String content;

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
