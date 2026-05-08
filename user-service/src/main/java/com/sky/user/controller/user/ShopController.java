package com.sky.user.controller.user;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.sky.common.api.result.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    @SentinelResource(value = "user-shop-status", blockHandler = "getStatusBlockHandler")
    public ResponseEntity<Result<Integer>> getStatus() {
        Integer status = (Integer) redisTemplate.opsForValue().get(KEY);
        log.info("获取店铺营业状态：{}", Integer.valueOf(1).equals(status) ? "营业中" : "打烊中");
        return ResponseEntity.ok(Result.success(status));
    }

    /**
     * 店铺状态接口限流兜底。
     *
     * @param ex Sentinel 阻断异常
     * @return 限流响应
     */
    public ResponseEntity<Result<Integer>> getStatusBlockHandler(BlockException ex) {
        log.warn("店铺状态接口被 Sentinel 限流: {}", ex.getClass().getSimpleName());
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(Result.error("请求过于频繁，请稍后再试"));
    }
}
