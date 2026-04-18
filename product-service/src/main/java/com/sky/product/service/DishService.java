package com.sky.product.service;

import com.sky.entity.Dish;
import com.sky.vo.DishVO;

import java.util.List;

/**
 * 菜品业务接口。
 */
public interface DishService {

    /**
     * 条件查询菜品及口味。
     *
     * @param dish 查询条件
     * @return 菜品视图列表
     */
    List<DishVO> listWithFlavor(Dish dish);
}
