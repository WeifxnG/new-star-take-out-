package com.sky.common.api.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 订单统计查询参数。
 *
 * <p>用于跨服务调用订单统计接口时统一承载时间范围和状态条件。</p>
 */
public class OrderMetricsQueryDTO implements Serializable {

    /**
     * 查询开始时间（不含）。
     */
    private LocalDateTime begin;

    /**
     * 查询结束时间（不含）。
     */
    private LocalDateTime end;

    /**
     * 订单状态，可为空；为空时表示不按状态过滤。
     */
    private Integer status;

    public LocalDateTime getBegin() {
        return begin;
    }

    public void setBegin(LocalDateTime begin) {
        this.begin = begin;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public void setEnd(LocalDateTime end) {
        this.end = end;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
