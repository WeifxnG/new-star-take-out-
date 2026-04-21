package com.sky.user.service;

import com.sky.common.api.dto.ShoppingCartItemDTO;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;

import java.util.List;

/**
 * 购物车业务接口。
 */
public interface ShoppingCartService {

    /**
     * 添加购物车。
     *
     * @param shoppingCartDTO 购物车入参
     */
    void addShoppingCart(ShoppingCartDTO shoppingCartDTO);

    /**
     * 查询当前用户购物车。
     *
     * @return 购物车列表
     */
    List<ShoppingCart> showShoppingCart();

    /**
     * 查询当前用户聚合展示用购物车。
     *
     * @return 聚合后的购物车列表
     */
    List<ShoppingCart> showShoppingCartForDisplay();

    /**
     * 清空当前用户购物车。
     */
    void cleanShoppingCart();

    /**
     * 从购物车减少一个商品份数。
     *
     * @param shoppingCartDTO 购物车入参
     */
    void sub(ShoppingCartDTO shoppingCartDTO);

    /**
     * 批量新增购物车条目。
     *
     * @param items 购物车条目列表
     */
    void insertBatch(List<ShoppingCartItemDTO> items);

    /**
     * 删除当前用户购物车中的失效商品条目。
     *
     * @param items 失效购物车条目列表
     */
    void removeInvalidItems(List<ShoppingCartItemDTO> items);
}
