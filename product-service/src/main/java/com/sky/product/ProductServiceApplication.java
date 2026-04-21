package com.sky.product;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * 商品服务启动入口。
 */
@SpringBootApplication(scanBasePackages = "com.sky")
@EnableCaching //开启缓存注解功能
public class ProductServiceApplication {

    /**
     * 商品服务启动方法。
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
    }
}
