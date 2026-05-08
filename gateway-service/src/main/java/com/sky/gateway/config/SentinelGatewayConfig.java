package com.sky.gateway.config;

import com.alibaba.csp.sentinel.adapter.gateway.sc.SentinelGatewayFilter;
import com.alibaba.csp.sentinel.adapter.gateway.sc.callback.GatewayCallbackManager;
import com.alibaba.csp.sentinel.adapter.gateway.sc.exception.SentinelGatewayBlockExceptionHandler;
import jakarta.annotation.PostConstruct;
import java.util.List;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.reactive.result.view.ViewResolver;
import org.springframework.http.codec.ServerCodecConfigurer;

/**
 * Sentinel 网关流控配置。
 *
 * <p>注册 Spring Cloud Gateway 适配器，并将限流响应统一为项目 JSON 结构。</p>
 */
@Configuration
public class SentinelGatewayConfig {

    private final List<ViewResolver> viewResolvers;

    private final ServerCodecConfigurer serverCodecConfigurer;

    private final GatewaySentinelBlockRequestHandler blockRequestHandler;

    /**
     * 构造方法注入 Gateway 异常处理所需组件。
     *
     * @param viewResolvers 视图解析器
     * @param serverCodecConfigurer WebFlux 编解码配置
     */
    public SentinelGatewayConfig(List<ViewResolver> viewResolvers,
                                 ServerCodecConfigurer serverCodecConfigurer,
                                 GatewaySentinelBlockRequestHandler blockRequestHandler) {
        this.viewResolvers = viewResolvers;
        this.serverCodecConfigurer = serverCodecConfigurer;
        this.blockRequestHandler = blockRequestHandler;
    }

    /**
     * 初始化 Sentinel 网关限流响应处理器。
     */
    @PostConstruct
    public void initBlockHandler() {
        GatewayCallbackManager.setBlockHandler(blockRequestHandler);
    }

    /**
     * 注册 Sentinel Gateway 全局过滤器，使网关路由资源可被 Sentinel 识别。
     *
     * @return Sentinel Gateway 过滤器
     */
    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    public GlobalFilter sentinelGatewayFilter() {
        return new SentinelGatewayFilter();
    }

    /**
     * 注册 Sentinel Gateway 异常处理器，接管默认限流异常页。
     *
     * @return Sentinel Gateway 异常处理器
     */
    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    public SentinelGatewayBlockExceptionHandler sentinelGatewayBlockExceptionHandler() {
        return new SentinelGatewayBlockExceptionHandler(viewResolvers, serverCodecConfigurer);
    }
}
