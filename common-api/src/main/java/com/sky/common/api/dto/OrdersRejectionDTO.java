package com.sky.common.api.dto;

import java.io.Serializable;

/**
 * 管理端拒单参数。
 */
public class OrdersRejectionDTO implements Serializable {

    private Long id;

    /**
     * 订单拒绝原因。
     */
    private String rejectionReason;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }
}
