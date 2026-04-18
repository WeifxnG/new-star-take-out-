package com.sky.user.controller.user;

import com.sky.common.api.result.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * C 端店铺相关接口。
 */
@RestController("userShopController")
@RequestMapping("/user/shop")
public class ShopController {

    /**
     * 店铺状态缓存键。
     */
    public static final String KEY = "SHOP_STATUS";

    private static final Logger log = LoggerFactory.getLogger(ShopController.class);

    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 构造方法注入。
     *
     * @param redisTemplate Redis 模板
     */
    public ShopController(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 获取店铺营业状态。
     *
     * @return 营业状态
     */
    @GetMapping("/status")
    public Result<Integer> getStatus() {
        Integer status = (Integer) redisTemplate.opsForValue().get(KEY);
        log.info("获取店铺营业状态：{}", Integer.valueOf(1).equals(status) ? "营业中" : "打烊中");
        return Result.success(status);
    }
}
