package com.sky.order.config;

import com.sky.common.api.constant.HeaderConstants;
import feign.RequestInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Feign 请求头透传配置。
 *
 * <p>阶段5用于将网关下发的身份信息继续透传到下游服务。</p>
 */
@Configuration
public class FeignHeaderRelayInterceptor {

    /**
     * 创建 Feign 请求拦截器并透传鉴权相关请求头。
     *
     * @return Feign 请求拦截器
     */
    @Bean
    public RequestInterceptor requestInterceptor() {
        return requestTemplate -> {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return;
            }

            HttpServletRequest request = attributes.getRequest();
            String authorization = request.getHeader(HeaderConstants.AUTHORIZATION);
            String userId = request.getHeader(HeaderConstants.X_USER_ID);

            if (authorization != null && !authorization.isBlank()) {
                requestTemplate.header(HeaderConstants.AUTHORIZATION, authorization);
            }
            if (userId != null && !userId.isBlank()) {
                requestTemplate.header(HeaderConstants.X_USER_ID, userId);
            }
        };
    }
}
