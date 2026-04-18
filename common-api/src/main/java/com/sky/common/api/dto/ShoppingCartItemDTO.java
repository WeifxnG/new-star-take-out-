package com.sky.common.api.dto;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 购物车条目跨服务传输对象。
 *
 * @param dishId 菜品 ID
 * @param setmealId 套餐 ID
 * @param dishFlavor 口味
 * @param number 数量
 * @param amount 金额
 * @param name 商品名称
 * @param image 商品图片
 */
public record ShoppingCartItemDTO(
        Long dishId,
        Long setmealId,
        String dishFlavor,
        Integer number,
        BigDecimal amount,
        String name,
        String image
) implements Serializable {
}
