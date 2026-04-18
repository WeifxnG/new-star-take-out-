package com.sky.user;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 用户服务启动入口。
 */
@SpringBootApplication(scanBasePackages = "com.sky")
@MapperScan(basePackages = "com.sky.user.mapper")
@EnableFeignClients(basePackages = "com.sky.common.api.client")
public class UserServiceApplication {

    /**
     * 用户服务启动方法。
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
