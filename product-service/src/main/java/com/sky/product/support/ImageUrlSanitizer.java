package com.sky.product.support;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 统一处理商品图片 URL，屏蔽已失效域名并返回兜底图片。
 */
@Component
public class ImageUrlSanitizer {

    @Value("${sky.image.fallback-url:https://java--sidadi.oss-cn-beijing.aliyuncs.com/ed3ce424-4e75-49d1-a0d7-5a1c82e19f73.png}")
    private String fallbackUrl;

    @Value("${sky.image.blocked-hosts:sky-itcast.oss-cn-beijing.aliyuncs.com}")
    private String blockedHostsText;

    private Set<String> blockedHosts;

    /**
     * 初始化被屏蔽域名列表。
     */
    @PostConstruct
    public void init() {
        blockedHosts = Arrays.stream(blockedHostsText.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .filter(value -> !value.isEmpty())
                .collect(Collectors.toSet());
    }

    /**
     * 将图片 URL 规范化为可访问地址。
     *
     * @param imageUrl 原始图片 URL
     * @return 规范化后图片 URL
     */
    public String sanitize(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) {
            return fallbackUrl;
        }

        String lowerCaseUrl = imageUrl.toLowerCase();
        for (String blockedHost : blockedHosts) {
            if (lowerCaseUrl.contains(blockedHost)) {
                return fallbackUrl;
            }
        }
        return imageUrl;
    }
}
