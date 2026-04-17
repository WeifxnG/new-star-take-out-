package com.sky.order.constant;

/**
 * Sentinel 资源名称常量。
 */
public final class SentinelResourceConstants {

    /**
     * 商品查询（Feign）资源名。
     */
    public static final String FEIGN_PRODUCT_QUERY_RESOURCE = "order:feign:product:getById";

    /**
     * 工具类禁止实例化。
     */
    private SentinelResourceConstants() {
    }
}
