package com.sky.product.service.impl;

import com.sky.common.api.dto.ProductDTO;
import com.sky.common.api.dto.ProductDetailDTO;
import com.sky.constant.StatusConstant;
import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.product.mapper.DishMapper;
import com.sky.product.mapper.SetmealMapper;
import com.sky.product.service.ProductCatalogService;
import com.sky.product.support.ImageUrlSanitizer;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 商品目录服务实现。
 *
 * <p>阶段7使用内存数据模拟最小业务链路。</p>
 */
@Service
public class ProductCatalogServiceImpl implements ProductCatalogService {

    private final DishMapper dishMapper;
    private final SetmealMapper setmealMapper;
    private final ImageUrlSanitizer imageUrlSanitizer;

    /**
     * 构造方法注入。
     *
     * @param dishMapper 菜品数据访问接口
     * @param setmealMapper 套餐数据访问接口
     * @param imageUrlSanitizer 图片地址规范化组件
     */
    public ProductCatalogServiceImpl(DishMapper dishMapper,
                                     SetmealMapper setmealMapper,
                                     ImageUrlSanitizer imageUrlSanitizer) {
        this.dishMapper = dishMapper;
        this.setmealMapper = setmealMapper;
        this.imageUrlSanitizer = imageUrlSanitizer;
    }

    /**
     * 按商品ID查询商品。
     *
     * @param id 商品ID
     * @return 商品信息
     */
    @Override
    public ProductDTO getById(Long id) {
        ProductDetailDTO dishProduct = getDishById(id);
        if (dishProduct != null) {
            return new ProductDTO(dishProduct.id(), dishProduct.name(), dishProduct.price(), null);
        }
        ProductDetailDTO setmealProduct = getSetmealById(id);
        if (setmealProduct == null) {
            return null;
        }
        return new ProductDTO(setmealProduct.id(), setmealProduct.name(), setmealProduct.price(), null);
    }

    /**
     * 按菜品 ID 查询商品。
     *
     * @param id 菜品 ID
     * @return 商品信息
     */
    @Override
    public ProductDetailDTO getDishById(Long id) {
        Dish dish = dishMapper.getById(id);
        if (dish == null || dish.getStatus() == null || dish.getStatus().equals(StatusConstant.DISABLE)) {
            return null;
        }
        return new ProductDetailDTO(
                dish.getId(),
                dish.getName(),
                dish.getPrice(),
                imageUrlSanitizer.sanitize(dish.getImage())
        );
    }

    /**
     * 按套餐 ID 查询商品。
     *
     * @param id 套餐 ID
     * @return 商品信息
     */
    @Override
    public ProductDetailDTO getSetmealById(Long id) {
        Setmeal setmeal = setmealMapper.getById(id);
        if (setmeal == null || setmeal.getStatus() == null || setmeal.getStatus().equals(StatusConstant.DISABLE)) {
            return null;
        }
        return new ProductDetailDTO(
                setmeal.getId(),
                setmeal.getName(),
                setmeal.getPrice(),
                imageUrlSanitizer.sanitize(setmeal.getImage())
        );
    }

    /**
     * 查询商品列表（简化版）。
     *
     * @return 商品列表
     */
    @Override
    public List<ProductDTO> listProducts() {
        Dish condition = Dish.builder().status(StatusConstant.ENABLE).build();
        List<Dish> dishList = dishMapper.list(condition);
        List<ProductDTO> result = new ArrayList<>();
        for (Dish dish : dishList) {
            result.add(new ProductDTO(dish.getId(), dish.getName(), dish.getPrice(), null));
        }
        return result;
    }
}
