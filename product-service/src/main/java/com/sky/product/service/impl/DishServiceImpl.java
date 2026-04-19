package com.sky.product.service.impl;

import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.product.mapper.DishFlavorMapper;
import com.sky.product.mapper.DishMapper;
import com.sky.product.service.DishService;
import com.sky.product.support.ImageUrlSanitizer;
import com.sky.vo.DishVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜品业务实现。
 */
@Service
public class DishServiceImpl implements DishService {

    private final DishMapper dishMapper;
    private final DishFlavorMapper dishFlavorMapper;
    private final ImageUrlSanitizer imageUrlSanitizer;

    /**
     * 构造方法注入。
     *
     * @param dishMapper 菜品数据访问接口
     * @param dishFlavorMapper 菜品口味数据访问接口
     * @param imageUrlSanitizer 图片地址规范化组件
     */
    public DishServiceImpl(DishMapper dishMapper,
                           DishFlavorMapper dishFlavorMapper,
                           ImageUrlSanitizer imageUrlSanitizer) {
        this.dishMapper = dishMapper;
        this.dishFlavorMapper = dishFlavorMapper;
        this.imageUrlSanitizer = imageUrlSanitizer;
    }

    /**
     * 条件查询菜品和口味。
     *
     * @param dish 查询条件
     * @return 菜品视图列表
     */
    @Override
    public List<DishVO> listWithFlavor(Dish dish) {
        List<Dish> dishList = dishMapper.list(dish);
        List<DishVO> dishVOList = new ArrayList<>();

        for (Dish currentDish : dishList) {
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(currentDish, dishVO);
            dishVO.setImage(imageUrlSanitizer.sanitize(dishVO.getImage()));
            List<DishFlavor> flavors = dishFlavorMapper.getByDishId(currentDish.getId());
            dishVO.setFlavors(flavors);
            dishVOList.add(dishVO);
        }

        return dishVOList;
    }
}
