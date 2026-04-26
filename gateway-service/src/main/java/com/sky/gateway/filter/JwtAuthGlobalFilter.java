package com.sky.gateway.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sky.common.api.constant.HeaderConstants;
import com.sky.common.api.result.Result;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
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
import org.springframework.util.StringUtils;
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
     * 管理员令牌中的员工ID声明键。
     */
    private static final String ADMIN_EMP_ID_CLAIM = "empId";

    /**
     * 历史小程序常用 token 头（兼容老链路）。
     */
    private static final String LEGACY_AUTHENTICATION = "authentication";

    /**
     * 历史小程序常用 token 头（兼容老链路）。
     */
    private static final String LEGACY_TOKEN = "token";

        /**
         * 仅允许服务间访问的内部接口前缀。
         */
        private static final List<String> INTERNAL_BLOCKED_PREFIX = List.of(
            "/user/inner",
            "/product/inner",
            "/order/inner"
        );

    /**
     * 过滤器日志。
     */
    private static final Logger log = LoggerFactory.getLogger(JwtAuthGlobalFilter.class);

    /**
     * 阶段5白名单路径。
     */
    private static final List<String> WHITE_LIST_PREFIX = List.of(
            "/admin/employee/login",
            "/ws/",
            "/user/login",
            "/user/register",
            "/user/user/login",
            "/user/shop/status",
            "/user/ping",
            "/notify/paySuccess",
            "/actuator/health",
            "/actuator/info"
    );

    /**
     * 用于序列化错误响应。
     */
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${security.jwt.secret}")
    private String jwtSecret;

    @Value("${security.jwt.admin-secret:${sky.jwt.admin-secret-key:itcast}}")
    private String adminJwtSecret;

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

        if (isBlockedInternalPath(normalizedPath)) {
            return forbidden(exchange, "内部接口禁止外部访问");
        }

        String token = extractToken(exchange.getRequest());
        if (!StringUtils.hasText(token)) {
            return unauthorized(exchange, "未登录或令牌格式错误");
        }

        boolean adminPath = isAdminPath(normalizedPath);

        try {
            Claims claims = parseClaims(token, adminPath ? adminJwtSecret : jwtSecret);

            if (adminPath) {
                Object empIdClaim = claims.get(ADMIN_EMP_ID_CLAIM);
                if (empIdClaim == null) {
                    return unauthorized(exchange, "令牌缺少员工标识");
                }

                ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                        .header(LEGACY_TOKEN, token)
                        .build();
                return chain.filter(exchange.mutate().request(mutatedRequest).build());
            }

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
            log.warn("JWT 校验失败, path={}, adminPath={}, message={}", path, adminPath, ex.getMessage());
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
     * 判断是否为管理端路径。
     *
     * @param path 归一化路径
     * @return 是否管理端路径
     */
    private boolean isAdminPath(String path) {
        return path.startsWith("/admin/");
    }

    /**
     * 判断是否命中外部禁用的内部路径。
     *
     * @param path 归一化路径
     * @return 是否命中
     */
    private boolean isBlockedInternalPath(String path) {
        return INTERNAL_BLOCKED_PREFIX.stream().anyMatch(prefix -> path.equals(prefix) || path.startsWith(prefix + "/"));
    }

    /**
     * 解析 JWT 声明。
     *
     * @param token JWT 字符串
     * @param secret 签名秘钥
     * @return claims
     */
    private Claims parseClaims(String token, String secret) {
        return Jwts.parser()
                .setSigningKey(secret.getBytes(StandardCharsets.UTF_8))
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 从请求头中提取 JWT。
     *
     * <p>优先使用标准 Authorization: Bearer xxx，同时兼容历史写法：
     * Authorization: xxx / authentication: xxx / token: xxx。</p>
     *
     * @param request 请求对象
     * @return 提取出的 token，提取失败返回 null
     */
    private String extractToken(ServerHttpRequest request) {
        String authorization = request.getHeaders().getFirst(HeaderConstants.AUTHORIZATION);
        if (StringUtils.hasText(authorization)) {
            if (authorization.startsWith("Bearer ")) {
                String bearerToken = authorization.substring(7).trim();
                return StringUtils.hasText(bearerToken) ? bearerToken : null;
            }
            return authorization.trim();
        }

        String legacyAuthentication = request.getHeaders().getFirst(LEGACY_AUTHENTICATION);
        if (StringUtils.hasText(legacyAuthentication)) {
            return legacyAuthentication.trim();
        }

        String legacyToken = request.getHeaders().getFirst(LEGACY_TOKEN);
        if (StringUtils.hasText(legacyToken)) {
            return legacyToken.trim();
        }

        return null;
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

    /**
     * 构造 403 禁止访问响应。
     *
     * @param exchange 请求上下文
     * @param message 错误信息
     * @return 响应完成信号
     */
    private Mono<Void> forbidden(ServerWebExchange exchange, String message) {
        try {
            byte[] payload = objectMapper.writeValueAsBytes(Result.error(message));
            exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
            exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
            return exchange.getResponse().writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(payload)));
        } catch (Exception ex) {
            exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
            return exchange.getResponse().setComplete();
        }
    }
}
