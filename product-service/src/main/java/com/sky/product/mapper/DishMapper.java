package com.sky.product.mapper;

import com.sky.entity.Dish;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 菜品数据访问接口。
 */
@Mapper
public interface DishMapper {

    /**
     * 按主键查询菜品。
     *
     * @param id 菜品 ID
     * @return 菜品信息
     */
    @Select("select * from dish where id = #{id}")
    Dish getById(Long id);

    /**
     * 按条件查询菜品。
     *
     * @param dish 查询条件
     * @return 菜品列表
     */
    List<Dish> list(Dish dish);
}
