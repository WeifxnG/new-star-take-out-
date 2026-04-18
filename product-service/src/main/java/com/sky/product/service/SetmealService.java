package com.sky.product.service;

import com.sky.entity.Setmeal;
import com.sky.vo.DishItemVO;

import java.util.List;

/**
 * 套餐业务接口。
 */
public interface SetmealService {

    /**
     * 条件查询套餐。
     *
     * @param setmeal 查询条件
     * @return 套餐列表
     */
    List<Setmeal> list(Setmeal setmeal);

    /**
     * 按套餐 ID 查询套餐菜品项。
     *
     * @param id 套餐 ID
     * @return 套餐菜品项列表
     */
    List<DishItemVO> getDishItemById(Long id);
}
