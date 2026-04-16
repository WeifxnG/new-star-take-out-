package com.sky.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 网关全局日志过滤器。
 *
 * <p>阶段 3 只做裸路由与链路观测，本过滤器仅记录请求路径、方法、状态码、耗时，
 * 不做任何鉴权拦截逻辑。</p>
 */
@Component
public class RequestLogGlobalFilter implements GlobalFilter, Ordered {

    /**
     * 过滤器日志对象。
     */
    private static final Logger log = LoggerFactory.getLogger(RequestLogGlobalFilter.class);

    /**
     * 交换上下文中记录开始时间的属性键。
     */
    private static final String START_TIME_ATTR = "gateway.start.time";

    /**
     * 过滤请求并在响应结束后打印访问日志。
     *
     * @param exchange 请求上下文
     * @param chain 过滤器链
     * @return 响应完成信号
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long startTime = System.currentTimeMillis();
        exchange.getAttributes().put(START_TIME_ATTR, startTime);
        ServerHttpRequest request = exchange.getRequest();

        return chain.filter(exchange).doFinally(signalType -> {
            Long begin = exchange.getAttribute(START_TIME_ATTR);
            long costMs = begin == null ? -1L : System.currentTimeMillis() - begin;
            int statusCode = exchange.getResponse().getStatusCode() == null
                    ? 0
                    : exchange.getResponse().getStatusCode().value();

            log.info("Gateway request path={}, method={}, status={}, costMs={}",
                    request.getURI().getPath(), request.getMethod(), statusCode, costMs);
        });
    }

    /**
     * 设置较高优先级，尽早进入过滤链做耗时统计。
     *
     * @return 过滤器顺序值
     */
    @Override
    public int getOrder() {
        return -1;
    }
}
