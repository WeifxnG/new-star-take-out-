package com.sky.product.mapper;

import com.sky.entity.DishFlavor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 菜品口味数据访问接口。
 */
@Mapper
public interface DishFlavorMapper {

    /**
     * 按菜品 ID 查询口味。
     *
     * @param dishId 菜品 ID
     * @return 口味列表
     */
    @Select("select * from dish_flavor where dish_id = #{dishId}")
    List<DishFlavor> getByDishId(Long dishId);
}
