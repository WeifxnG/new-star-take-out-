package com.sky.common.api.dto;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 提交订单请求参数。
 *
 * @param productId 商品 ID
 * @param quantity 购买数量
 */
public record OrderSubmitRequestDTO(
        @NotNull(message = "商品ID不能为空") Long productId,
        @NotNull(message = "购买数量不能为空") @Min(value = 1, message = "购买数量至少为1") Integer quantity
) implements Serializable {
}
