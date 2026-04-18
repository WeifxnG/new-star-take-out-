package com.sky.product.mapper;

import com.sky.entity.Category;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 分类数据访问接口。
 */
@Mapper
public interface CategoryMapper {

    /**
     * 按类型查询启用状态的分类。
     *
     * @param type 分类类型
     * @return 分类列表
     */
    List<Category> getByType(Integer type);
}
