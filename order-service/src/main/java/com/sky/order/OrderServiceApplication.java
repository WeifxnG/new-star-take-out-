package com.sky.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 订单服务启动入口。
 */
@EnableFeignClients(basePackages = "com.sky")
@EnableScheduling
@SpringBootApplication(scanBasePackages = "com.sky")
public class OrderServiceApplication {

    /**
     * 订单服务启动方法。
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
