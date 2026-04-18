package com.sky.product.service;

import com.sky.common.api.dto.ProductDTO;
import com.sky.common.api.dto.ProductDetailDTO;
import java.util.List;

/**
 * 商品目录服务接口。
 */
public interface ProductCatalogService {

    /**
     * 按商品ID查询商品。
     *
     * @param id 商品ID
     * @return 商品信息
     */
    ProductDTO getById(Long id);

    /**
     * 按菜品 ID 查询商品。
     *
     * @param id 菜品 ID
     * @return 商品信息
     */
    ProductDetailDTO getDishById(Long id);

    /**
     * 按套餐 ID 查询商品。
     *
     * @param id 套餐 ID
     * @return 商品信息
     */
    ProductDetailDTO getSetmealById(Long id);

    /**
     * 查询商品列表（简化版）。
     *
     * @return 商品列表
     */
    List<ProductDTO> listProducts();
}
