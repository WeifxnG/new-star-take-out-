package com.sky.common.api.vo;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 提交订单返回对象。
 *
 * @param orderNo 订单号
 * @param productName 商品名称
 * @param quantity 购买数量
 * @param totalAmount 订单总金额
 * @param userId 下单用户ID
 */
public record OrderSubmitVO(
        String orderNo,
        String productName,
        Integer quantity,
        BigDecimal totalAmount,
        String userId
) implements Serializable {
}
