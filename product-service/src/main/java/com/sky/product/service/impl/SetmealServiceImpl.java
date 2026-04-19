package com.sky.product.service.impl;

import com.sky.entity.Setmeal;
import com.sky.product.mapper.SetmealMapper;
import com.sky.product.service.SetmealService;
import com.sky.product.support.ImageUrlSanitizer;
import com.sky.vo.DishItemVO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 套餐业务实现。
 */
@Service
public class SetmealServiceImpl implements SetmealService {

    private final SetmealMapper setmealMapper;
    private final ImageUrlSanitizer imageUrlSanitizer;

    /**
     * 构造方法注入。
     *
     * @param setmealMapper 套餐数据访问接口
     * @param imageUrlSanitizer 图片地址规范化组件
     */
    public SetmealServiceImpl(SetmealMapper setmealMapper, ImageUrlSanitizer imageUrlSanitizer) {
        this.setmealMapper = setmealMapper;
        this.imageUrlSanitizer = imageUrlSanitizer;
    }

    /**
     * 条件查询套餐。
     *
     * @param setmeal 查询条件
     * @return 套餐列表
     */
    @Override
    public List<Setmeal> list(Setmeal setmeal) {
        List<Setmeal> setmealList = setmealMapper.list(setmeal);
        for (Setmeal currentSetmeal : setmealList) {
            currentSetmeal.setImage(imageUrlSanitizer.sanitize(currentSetmeal.getImage()));
        }
        return setmealList;
    }

    /**
     * 按套餐 ID 查询套餐菜品项。
     *
     * @param id 套餐 ID
     * @return 套餐菜品项列表
     */
    @Override
    public List<DishItemVO> getDishItemById(Long id) {
        List<DishItemVO> dishItemVOList = setmealMapper.getDishItemBySetmealId(id);
        for (DishItemVO dishItemVO : dishItemVOList) {
            dishItemVO.setImage(imageUrlSanitizer.sanitize(dishItemVO.getImage()));
        }
        return dishItemVOList;
    }
}
