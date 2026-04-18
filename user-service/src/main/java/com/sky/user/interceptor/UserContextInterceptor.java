package com.sky.user.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sky.common.api.constant.HeaderConstants;
import com.sky.common.api.result.Result;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/**
 * 用户上下文拦截器。
 */
@Component
public class UserContextInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 在控制器执行前，将网关透传的用户 ID 写入线程上下文。
     *
     * @param request 请求
     * @param response 响应
     * @param handler 处理器
     * @return 是否继续执行
     * @throws Exception 处理异常
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String userIdHeader = request.getHeader(HeaderConstants.X_USER_ID);
        if (!StringUtils.hasText(userIdHeader)) {
            writeUnauthorized(response);
            return false;
        }

        try {
            BaseContext.setCurrentId(Long.valueOf(userIdHeader));
            return true;
        } catch (NumberFormatException ex) {
            writeUnauthorized(response);
            return false;
        }
    }

    /**
     * 请求结束后清理线程上下文，避免线程复用导致串数据。
     *
     * @param request 请求
     * @param response 响应
     * @param handler 处理器
     * @param ex 异常
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        BaseContext.removeCurrentId();
    }

    /**
     * 输出 401 响应。
     *
     * @param response 响应
     * @throws Exception 序列化异常
     */
    private void writeUnauthorized(HttpServletResponse response) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(MessageConstant.USER_NOT_LOGIN)));
    }
}
