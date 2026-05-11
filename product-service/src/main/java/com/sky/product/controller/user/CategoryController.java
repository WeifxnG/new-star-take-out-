package com.sky.product.controller.user;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.sky.common.api.result.Result;
import com.sky.entity.Category;
import com.sky.product.service.CategoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * C 端分类接口。
 */
@RestController("productUserCategoryController")
@RequestMapping("/user/category")
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * 构造方法注入。
     *
     * @param categoryService 分类业务接口
     */
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * 查询分类。
     *
     * @param type 分类类型
     * @return 分类列表
     */
    @GetMapping("/list")
    @SentinelResource(value = "product-category-list", blockHandler = "categoryListBlockHandler")
    public Result<List<Category>> list(Integer type) {
        List<Category> list = categoryService.list(type);
        return Result.success(list);
    }

    public Result<List<Category>> categoryListBlockHandler(Integer type, BlockException ex) {
        return Result.error("商品分类接口被限流");
    }
}
