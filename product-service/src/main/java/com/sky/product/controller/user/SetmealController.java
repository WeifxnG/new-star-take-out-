package com.sky.product.controller.user;

import com.sky.common.api.result.Result;
import com.sky.constant.StatusConstant;
import com.sky.entity.Setmeal;
import com.sky.product.service.SetmealService;
import com.sky.vo.DishItemVO;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * C 端套餐浏览接口。
 */
@RestController("productUserSetmealController")
@RequestMapping("/user/setmeal")
public class SetmealController {

    private final SetmealService setmealService;

    /**
     * 构造方法注入。
     *
     * @param setmealService 套餐业务接口
     */
    public SetmealController(SetmealService setmealService) {
        this.setmealService = setmealService;
    }

    /**
     * 按分类查询套餐。
     *
     * @param categoryId 分类 ID
     * @return 套餐列表
     */
    @GetMapping("/list")
    @Cacheable(cacheNames = "setmealCacheV2", key = "#categoryId")
    public Result<List<Setmeal>> list(Long categoryId) {
        Setmeal setmeal = new Setmeal();
        setmeal.setCategoryId(categoryId);
        setmeal.setStatus(StatusConstant.ENABLE);
        List<Setmeal> list = setmealService.list(setmeal);
        return Result.success(list);
    }

    /**
     * 根据套餐 ID 查询包含的菜品列表。
     *
     * @param id 套餐 ID
     * @return 菜品项列表
     */
    @GetMapping("/dish/{id}")
    public Result<List<DishItemVO>> dishList(@PathVariable("id") Long id) {
        List<DishItemVO> list = setmealService.getDishItemById(id);
        return Result.success(list);
    }
}
