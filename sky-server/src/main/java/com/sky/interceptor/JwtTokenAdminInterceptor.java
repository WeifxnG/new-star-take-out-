package com.sky.interceptor;

import com.sky.constant.JwtClaimsConstant;
import com.sky.context.BaseContext;
import com.sky.properties.JwtProperties;
import com.sky.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * jwt令牌校验的拦截器
 */
@Component
@Slf4j
public class JwtTokenAdminInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtProperties jwtProperties;

    /**
     * jwt令牌校验的拦截器
     *
     * @param request
     * @param response
     * @param handler
     * @return
     * @throws Exception
     */
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //判断当前拦截的请求是否为Controller的方法
        if (!(handler instanceof HandlerMethod)) {
            //当前拦截的不是controller方法，直接放行
            return true;
        }

        //1.从请求头中获取jwt令牌
        String token = request.getHeader(jwtProperties.getAdminTokenName());

        //2校验令牌
        try {
            log.info("jwt校验:{}", token);
            Claims claims = JwtUtil.parseJWT(jwtProperties.getAdminSecretKey(), token);
            Long empId = Long.valueOf(claims.get(JwtClaimsConstant.EMP_ID).toString());
            log.info("当前员工id: {}", empId);
            //将当前登录用户的id保存到当前线程的LocalThread中
            BaseContext.setCurrentId(empId);
            //3.通过校验，放行
            return true;
        } catch (Exception ex) {
            //4.校验不通过，设置响应状态码为401，响应体提示令牌无效
            response.setStatus(401);
            return false;
        }
    }
}

