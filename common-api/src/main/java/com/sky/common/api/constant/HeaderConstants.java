package com.sky.common.api.constant;

/**
 * 服务间请求头常量定义。
 */
public final class HeaderConstants {

    /**
     * 标准 Authorization 请求头。
     */
    public static final String AUTHORIZATION = "Authorization";

    /**
     * 网关透传的用户标识请求头。
     */
    public static final String X_USER_ID = "X-User-Id";

    /**
     * 工具类不允许实例化。
     */
    private HeaderConstants() {
    }
}
