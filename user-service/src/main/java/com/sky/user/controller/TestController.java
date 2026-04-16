package com.sky.user.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户服务测试控制器。
 *
 * <p>用于联调阶段快速验证网关路由和服务连通性。</p>
 */
@RestController
@RequestMapping("/user")
public class TestController {

    /**
     * 当前服务名称。
     */
    @Value("${spring.application.name:user-service}")
    private String serviceName;

    /**
     * 测试服务存活与路由转发是否正常。
     *
     * @return 包含当前服务名称的响应字符串
     */
    @GetMapping("/ping")
    public String ping() {
        return "pong from " + serviceName;
    }
}
