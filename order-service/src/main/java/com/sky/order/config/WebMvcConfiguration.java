package com.sky.order.config;

import com.sky.order.interceptor.UserContextInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 订单服务 MVC 配置。
 */
@Configuration
public class WebMvcConfiguration implements WebMvcConfigurer {

    private final UserContextInterceptor userContextInterceptor;

    /**
     * 构造方法注入。
     *
     * @param userContextInterceptor 用户上下文拦截器
     */
    public WebMvcConfiguration(UserContextInterceptor userContextInterceptor) {
        this.userContextInterceptor = userContextInterceptor;
    }

    /**
     * 注册拦截器，校验用户端订单接口身份。
     *
     * @param registry 拦截器注册器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(userContextInterceptor)
                .addPathPatterns("/order/**")
                .excludePathPatterns("/order/inner/**");
    }
}
