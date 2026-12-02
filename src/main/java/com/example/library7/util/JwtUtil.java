package com.example.library7.util;

import com.example.library7.common.BizException;
import com.example.library7.common.LoginUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具类：负责签发与解析令牌，令牌中携带用户 ID、姓名与角色，用于无状态鉴权。
 *
 * @author 169Java
 * @date 2026-12-02
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expire-minutes:120}")
    private long expireMinutes;

    private SecretKey secretKey;

    @PostConstruct
    public void init() {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 签发 JWT。
     *
     * @param user 登录用户
     * @return 令牌字符串
     */
    public String generateToken(LoginUser user) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + expireMinutes * 60_000L);
        return Jwts.builder()
                .subject(user.getUsername())
                .claim("uid", user.getId())
                .claim("name", user.getName())
                .claim("role", user.getRole())
                .issuedAt(now)
                .expiration(expiration)
                .signWith(secretKey)
                .compact();
    }

    /**
     * 解析 JWT 并还原登录用户。
     *
     * @param token 令牌字符串
     * @return 登录用户
     * @throws BizException 令牌无效或已过期时抛出 401
     */
    public LoginUser parseToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            Number userId = claims.get("uid", Number.class);
            return new LoginUser(
                    userId == null ? null : userId.longValue(),
                    claims.getSubject(),
                    claims.get("name", String.class),
                    claims.get("role", String.class));
        } catch (JwtException | IllegalArgumentException e) {
            throw new BizException(401, "登录状态已失效，请重新登录");
        }
    }

    public long getExpireSeconds() {
        return expireMinutes * 60L;
    }
}
