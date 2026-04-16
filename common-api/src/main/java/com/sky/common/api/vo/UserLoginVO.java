package com.sky.common.api.vo;

import java.io.Serializable;

/**
 * 用户登录返回对象。
 *
 * @param token JWT 访问令牌
 * @param expireAt 令牌过期时间戳（毫秒）
 */
public record UserLoginVO(String token, Long expireAt) implements Serializable {
}
