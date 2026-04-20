package com.sky.common.api.dto;

import java.io.Serializable;

/**
 * 管理端取消订单参数。
 */
public class OrdersCancelDTO implements Serializable {

    private Long id;

    /**
     * 订单取消原因。
     */
    private String cancelReason;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCancelReason() {
        return cancelReason;
    }

    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }
}
