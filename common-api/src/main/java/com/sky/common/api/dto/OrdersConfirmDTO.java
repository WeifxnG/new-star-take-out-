package com.sky.common.api.dto;

import java.io.Serializable;

/**
 * 管理端接单参数。
 */
public class OrdersConfirmDTO implements Serializable {

    private Long id;

    /**
     * 订单状态 1待付款 2待接单 3已接单 4派送中 5已完成 6已取消 7退款。
     */
    private Integer status;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
