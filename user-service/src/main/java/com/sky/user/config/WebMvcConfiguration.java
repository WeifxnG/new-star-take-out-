package com.sky.user.config;

import com.sky.user.interceptor.UserContextInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 用户服务 MVC 配置。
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
     * 注册拦截器，只拦截需要用户身份的 C 端业务接口。
     *
     * @param registry 拦截器注册器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(userContextInterceptor)
                .addPathPatterns("/user/addressBook/**", "/user/shoppingCart/**", "/user/shop/**", "/user/inner/**")
                .excludePathPatterns("/user/shop/status");
    }
}
