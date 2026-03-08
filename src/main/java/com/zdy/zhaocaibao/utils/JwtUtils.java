package com.zdy.zhaocaibao.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;

@Slf4j
public class JwtUtils {

    // 密钥，实际项目中应该配置在 application.yml 中
    private static final String SECRET = "zhaocaibao_secret_key";
    // 过期时间 24小时
    private static final long EXPIRE = 604800000;

    /**
     * 生成token
     * @param userId 用户ID
     * @return token
     */
    public static String generateToken(Long userId) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + EXPIRE);

        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .setIssuedAt(now)
                .setExpiration(expiration)
                .signWith(SignatureAlgorithm.HS256, SECRET)
                .compact();
    }

    /**
     * 生成 token（带 avatar）
     * @param userId 用户 ID
     * @param avatar 用户头像
     * @return token
     */
    public static String generateToken(Long userId, String avatar) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + EXPIRE);

        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("avatar", avatar != null ? avatar : "")
                .setIssuedAt(now)
                .setExpiration(expiration)
                .signWith(SignatureAlgorithm.HS256, SECRET)
                .compact();
    }

    /**
     * 解析token
     * @param token token
     * @return Claims
     */
    public static Claims getClaimsByToken(String token) {
        try {
            return Jwts.parser()
                    .setSigningKey(SECRET)
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            log.debug("validate is token error ", e);
            return null;
        }
    }

    /**
     * 判断token是否过期
     * @param expiration 过期时间
     * @return boolean
     */
    public static boolean isTokenExpired(Date expiration) {
        return expiration.before(new Date());
    }
}
