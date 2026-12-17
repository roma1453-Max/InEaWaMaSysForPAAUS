package com.roma1453.ineawamasysforpaaus.common.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类
 * 用于生成、解析、校验 Token
 */
@Slf4j
@Component
public class JwtUtils {

    /** 密钥（从配置读取，长度需 >= 32 字节以满足 哈希256 要求） */
    @Value("${sport-warning.jwt.secret}")
    private String secret;

    /** 过期时间（秒） */
    @Value("${sport-warning.jwt.expire}")
    private Long expire;

    /** Token 请求头名称 */
    @Value("${sport-warning.jwt.header}")
    private String header;

    /** Token 前缀 */
    private static final String TOKEN_PREFIX = "Bearer ";

    /** 载荷中的用户 ID key */
    public static final String CLAIM_USER_ID = "userId";

    /** 载荷中的用户名 key */
    public static final String CLAIM_USERNAME = "username";

    /** 载荷中的角色 key */
    public static final String CLAIM_ROLE = "role";

    /** 密钥配置校验 */
    @PostConstruct
    public void validateJwtConfig() {
        if (secret == null ||
                secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "JWT 密钥长度不能少于 32 字节"
            );
        }

        if (expire == null || expire <= 0) {
            throw new IllegalStateException(
                    "JWT 过期时间必须大于 0"
            );
        }
    }

    /**
     * 获取签名密钥
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /* ========== 生成 Token ========== */

    /**
     * 生成 Token（仅携带用户 ID 和用户名）
     */
    public String generateToken(Long userId, String username) {
        return generateToken(userId, username, null);
    }

    /**
     * 生成 Token（携带角色）
     */
    public String generateToken(Long userId, String username, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(CLAIM_USER_ID, userId);
        claims.put(CLAIM_USERNAME, username);
        if (role != null) {
            claims.put(CLAIM_ROLE, role);
        }
        return createToken(claims, username);
    }

    private String createToken(Map<String, Object> claims, String subject) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + expire * 1000);

        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(getSigningKey())
                .compact();
    }

    /* ========== 解析 Token ========== */

    /**
     * 解析 Token，返回 Claims（解析失败返回 null）
     */
    public Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            log.warn("Token 已过期: {}", e.getMessage());
            return null;
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Token 解析失败，异常类型：{}",
                    e.getClass().getSimpleName());
            return null;
        }
    }

    /* ========== 校验 Token ========== */

    /**
     * 校验 Token 是否有效（签名正确且未过期）
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.warn("Token 已过期");
            return false;
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Token 校验失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 判断 Token 是否已过期
     */
    public boolean isExpired(String token) {
        try {
            Claims claims = parseToken(token);
            return claims == null || claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return true;
        }
    }

    /* ========== 从 Token 中提取信息 ========== */

    public Long getUserId(String token) {
        Claims claims = parseToken(token);
        if (claims == null) {
            return null;
        }
        try {
            Object userId = claims.get(CLAIM_USER_ID);

            if (userId == null) {
                return null;
            }
            return Long.valueOf(userId.toString());

        } catch (NumberFormatException e) {
            log.warn("Token 中的用户 ID 格式错误");
            return null;
        }
    }

        public String getUsername(String token) {
        Claims claims = parseToken(token);
        return claims == null ? null : claims.get(CLAIM_USERNAME, String.class);
    }

    public String getRole(String token) {
        Claims claims = parseToken(token);
        return claims == null ? null : claims.get(CLAIM_ROLE, String.class);
    }

    /**
     * 获取 Token 过期时间（毫秒时间戳）
     */
    public long getExpiration(String token) {
        Claims claims = parseToken(token);
        return claims == null ? 0 : claims.getExpiration().getTime();
    }

    /* ========== 从 HTTP 请求中提取 Token ========== */

    /**
     * 从请求头中提取 Token（去掉 "Bearer " 前缀）
     */
    public String getTokenFromRequest(HttpServletRequest request) {

        if (request == null) {
            return null;
        }

        String bearer = request.getHeader(header);

        if (!StringUtils.hasText(bearer)) {
            return null;
        }

        bearer = bearer.trim();

        if (bearer.length() <= TOKEN_PREFIX.length()
                || !bearer.regionMatches(
                true, 0,
                TOKEN_PREFIX, 0,
                TOKEN_PREFIX.length())) {
            return null;
        }

        return bearer.substring(TOKEN_PREFIX.length()).trim();
    }

    /**
     * 获取过期秒数（供登录接口返回给前端）
     */
    public Long getExpireSeconds() {
        return expire;
    }
}
