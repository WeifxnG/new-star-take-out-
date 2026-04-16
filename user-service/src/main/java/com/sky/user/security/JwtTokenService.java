package com.sky.user.security;

import com.sky.common.api.vo.UserLoginVO;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * JWT 令牌签发服务。
 */
@Service
public class JwtTokenService {

    @Value("${security.jwt.secret}")
    private String jwtSecret;

    @Value("${security.jwt.expire-seconds:7200}")
    private long expireSeconds;

    /**
     * 为指定用户签发 JWT 令牌。
     *
     * @param userId 用户ID
     * @param username 用户名
     * @return 登录返回对象
     */
    public UserLoginVO issueToken(Long userId, String username) {
        Instant now = Instant.now();
        Instant expireAt = now.plusSeconds(expireSeconds);

        String token = Jwts.builder()
                .setSubject(username)
                .claim("userId", userId)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(expireAt))
                .signWith(Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256)
                .compact();

        return new UserLoginVO(token, expireAt.toEpochMilli());
    }
}
