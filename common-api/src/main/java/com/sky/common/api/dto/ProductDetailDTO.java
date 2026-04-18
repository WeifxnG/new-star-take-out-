package com.sky.common.api.dto;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品明细跨服务传输对象。
 *
 * @param id 商品 ID
 * @param name 商品名称
 * @param price 商品价格
 * @param image 商品图片
 */
public record ProductDetailDTO(Long id, String name, BigDecimal price, String image) implements Serializable {
}
