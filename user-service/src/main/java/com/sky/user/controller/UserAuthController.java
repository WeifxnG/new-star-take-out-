package com.sky.user.controller;

import com.sky.common.api.dto.UserLoginRequestDTO;
import com.sky.common.api.result.Result;
import com.sky.common.api.vo.UserLoginVO;
import com.sky.user.security.JwtTokenService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户认证控制器。
 *
 * <p>阶段5提供登录入口并签发 JWT，供网关鉴权使用。</p>
 */
@RestController
@RequestMapping("/user")
public class UserAuthController {

    private final JwtTokenService jwtTokenService;

    /**
     * 构造方法注入。
     *
     * @param jwtTokenService JWT 服务
     */
    public UserAuthController(JwtTokenService jwtTokenService) {
        this.jwtTokenService = jwtTokenService;
    }

    /**
     * 登录接口（简化版）。
     *
     * @param requestDTO 登录请求
     * @return 登录结果
     */
    @PostMapping("/login")
    public Result<UserLoginVO> login(@Valid @RequestBody UserLoginRequestDTO requestDTO) {
        Long userId = Math.abs((long) requestDTO.username().hashCode());
        UserLoginVO loginVO = jwtTokenService.issueToken(userId, requestDTO.username());
        return Result.success(loginVO);
    }

    /**
     * 注册接口（占位实现）。
     *
     * @param requestDTO 注册请求
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result<String> register(@Valid @RequestBody UserLoginRequestDTO requestDTO) {
        return Result.success("注册成功: " + requestDTO.username());
    }
}
