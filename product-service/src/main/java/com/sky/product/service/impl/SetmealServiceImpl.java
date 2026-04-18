package com.sky.product.service.impl;

import com.sky.entity.Setmeal;
import com.sky.product.mapper.SetmealMapper;
import com.sky.product.service.SetmealService;
import com.sky.vo.DishItemVO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 套餐业务实现。
 */
@Service
public class SetmealServiceImpl implements SetmealService {

    private final SetmealMapper setmealMapper;

    /**
     * 构造方法注入。
     *
     * @param setmealMapper 套餐数据访问接口
     */
    public SetmealServiceImpl(SetmealMapper setmealMapper) {
        this.setmealMapper = setmealMapper;
    }

    /**
     * 条件查询套餐。
     *
     * @param setmeal 查询条件
     * @return 套餐列表
     */
    @Override
    public List<Setmeal> list(Setmeal setmeal) {
        return setmealMapper.list(setmeal);
    }

    /**
     * 按套餐 ID 查询套餐菜品项。
     *
     * @param id 套餐 ID
     * @return 套餐菜品项列表
     */
    @Override
    public List<DishItemVO> getDishItemById(Long id) {
        return setmealMapper.getDishItemBySetmealId(id);
    }
}
