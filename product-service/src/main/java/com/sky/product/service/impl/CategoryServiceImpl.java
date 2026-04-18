package com.sky.product.service.impl;

import com.sky.entity.Category;
import com.sky.product.mapper.CategoryMapper;
import com.sky.product.service.CategoryService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 分类业务实现。
 */
@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    /**
     * 构造方法注入。
     *
     * @param categoryMapper 分类数据访问接口
     */
    public CategoryServiceImpl(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    /**
     * 按类型查询分类。
     *
     * @param type 分类类型
     * @return 分类列表
     */
    @Override
    public List<Category> list(Integer type) {
        return categoryMapper.getByType(type);
    }
}
