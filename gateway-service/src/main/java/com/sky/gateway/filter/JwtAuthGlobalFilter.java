package com.sky.gateway.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sky.common.api.constant.HeaderConstants;
import com.sky.common.api.result.Result;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * 网关 JWT 鉴权过滤器。
 *
 * <p>阶段5在网关侧统一校验 JWT，成功后写入用户头信息供下游服务透传。</p>
 */
@Component
public class JwtAuthGlobalFilter implements GlobalFilter, Ordered {

    /**
     * 过滤器日志。
     */
    private static final Logger log = LoggerFactory.getLogger(JwtAuthGlobalFilter.class);

    /**
     * 阶段5白名单路径。
     */
    private static final List<String> WHITE_LIST_PREFIX = List.of(
            "/user/login",
            "/user/register",
            "/user/ping",
            "/actuator/health",
            "/actuator/info"
    );

    /**
     * 用于序列化错误响应。
     */
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${security.jwt.secret}")
    private String jwtSecret;

    /**
     * 校验 JWT 并向下游透传用户标识。
     *
     * @param exchange 请求上下文
     * @param chain 过滤器链
     * @return 响应完成信号
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        String normalizedPath = normalizePath(path);
        HttpMethod method = exchange.getRequest().getMethod();

        if (method == HttpMethod.OPTIONS || isWhitelisted(normalizedPath)) {
            return chain.filter(exchange);
        }

        String authorization = exchange.getRequest().getHeaders().getFirst(HeaderConstants.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return unauthorized(exchange, "未登录或令牌格式错误");
        }

        String token = authorization.substring(7);
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8)))
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            Object userIdClaim = claims.get("userId");
            if (userIdClaim == null) {
                return unauthorized(exchange, "令牌缺少用户标识");
            }

            String userId = String.valueOf(userIdClaim);
            ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                    .header(HeaderConstants.X_USER_ID, userId)
                    .build();
            return chain.filter(exchange.mutate().request(mutatedRequest).build());
        } catch (Exception ex) {
            log.warn("JWT 校验失败, path={}, message={}", path, ex.getMessage());
            return unauthorized(exchange, "令牌无效或已过期");
        }
    }

    /**
     * 设置高优先级，保证先于业务路由执行鉴权。
     *
     * @return 过滤器顺序
     */
    @Override
    public int getOrder() {
        return -2;
    }

    /**
     * 判断请求路径是否属于白名单。
     *
     * @param path 请求路径
     * @return 是否白名单
     */
    private boolean isWhitelisted(String path) {
        return WHITE_LIST_PREFIX.stream().anyMatch(path::startsWith);
    }

    /**
     * 统一去掉网关对外暴露的 /api 前缀，便于内部白名单复用。
     *
     * @param path 网关收到的原始路径
     * @return 归一化后的路径
     */
    private String normalizePath(String path) {
        if (path == null || path.isBlank()) {
            return "/";
        }
        if (path.startsWith("/api/")) {
            return path.substring(4);
        }
        if ("/api".equals(path)) {
            return "/";
        }
        return path;
    }

    /**
     * 构造 401 未授权响应。
     *
     * @param exchange 请求上下文
     * @param message 错误信息
     * @return 响应完成信号
     */
    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        try {
            byte[] payload = objectMapper.writeValueAsBytes(Result.error(message));
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
            return exchange.getResponse().writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(payload)));
        } catch (Exception ex) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
    }
}
