package com.sky.product.service;

import com.sky.entity.Category;

import java.util.List;

/**
 * 分类业务接口。
 */
public interface CategoryService {

    /**
     * 按类型查询分类。
     *
     * @param type 分类类型
     * @return 分类列表
     */
    List<Category> list(Integer type);
}
