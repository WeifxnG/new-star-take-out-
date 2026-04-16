package com.sky.common.api.dto;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品跨服务传输对象。
 *
 * @param id 商品 ID
 * @param name 商品名称
 * @param price 商品价格
 * @param stock 商品库存
 */
public record ProductDTO(Long id, String name, BigDecimal price, Integer stock) implements Serializable {
}
