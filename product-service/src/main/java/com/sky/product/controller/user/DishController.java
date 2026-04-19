package com.sky.product.controller.user;

import com.sky.common.api.result.Result;
import com.sky.constant.StatusConstant;
import com.sky.entity.Dish;
import com.sky.product.service.DishService;
import com.sky.product.support.ImageUrlSanitizer;
import com.sky.vo.DishVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * C 端菜品浏览接口。
 */
@RestController("productUserDishController")
@RequestMapping("/user/dish")
public class DishController {

    private static final Logger log = LoggerFactory.getLogger(DishController.class);

    private final DishService dishService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ImageUrlSanitizer imageUrlSanitizer;

    /**
     * 构造方法注入。
     *
     * @param dishService 菜品业务接口
     * @param redisTemplate Redis 模板
     * @param imageUrlSanitizer 图片地址规范化组件
     */
    public DishController(DishService dishService,
                          RedisTemplate<String, Object> redisTemplate,
                          ImageUrlSanitizer imageUrlSanitizer) {
        this.dishService = dishService;
        this.redisTemplate = redisTemplate;
        this.imageUrlSanitizer = imageUrlSanitizer;
    }

    /**
     * 根据分类 ID 查询菜品。
     *
     * @param categoryId 分类 ID
     * @return 菜品列表
     */
    @GetMapping("/list")
    @SuppressWarnings("unchecked")
    public Result<List<DishVO>> list(Long categoryId) {
        String key = "dish_v2_" + categoryId;

        List<DishVO> cached = (List<DishVO>) redisTemplate.opsForValue().get(key);
        if (cached != null) {
            for (DishVO dishVO : cached) {
                dishVO.setImage(imageUrlSanitizer.sanitize(dishVO.getImage()));
            }
            log.debug("从 Redis 命中菜品缓存, key={}", key);
            return Result.success(cached);
        }

        Dish dish = new Dish();
        dish.setCategoryId(categoryId);
        dish.setStatus(StatusConstant.ENABLE);

        List<DishVO> list = dishService.listWithFlavor(dish);
        redisTemplate.opsForValue().set(key, list);
        return Result.success(list);
    }
}
