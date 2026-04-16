package com.sky.common.api.dto;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 用户登录请求参数。
 *
 * @param username 用户名
 * @param password 密码
 */
public record UserLoginRequestDTO(
        @NotBlank(message = "用户名不能为空") String username,
        @NotBlank(message = "密码不能为空") String password
) implements Serializable {
}
