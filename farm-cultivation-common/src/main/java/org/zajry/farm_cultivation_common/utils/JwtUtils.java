package org.zajry.farm_cultivation_common.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Date;

public class JwtUtils {

    // 从环境变量读取 JWT 密钥，开发环境提供默认值
    private static String getJwtSecret() {
        String env = System.getenv("JWT_SECRET");
        if (env != null && !env.isBlank()) return env;
        String prop = System.getProperty("JWT_SECRET");
        if (prop != null && !prop.isBlank()) return prop;
        return "FarmCultivation@2024!JwtSecretKey#VeryLongString";
    }
    private static final String SECRET = getJwtSecret();
    private static final SecretKey KEY = new SecretKeySpec(
            SECRET.getBytes(StandardCharsets.UTF_8), SignatureAlgorithm.HS256.getJcaName());
    private static final long EXPIRE = 86400000;

    public static String createToken(Long userId, String username) {
        Date now = new Date();
        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("username", username)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + EXPIRE))
                .signWith(KEY)
                .compact();
    }

    public static Long getUserIdFromToken(String token) {
        return Long.valueOf(parseToken(token).getBody().getSubject());
    }

    public static String getUsernameFromToken(String token) {
        return parseToken(token).getBody().get("username", String.class);
    }

    public static boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private static Jws<Claims> parseToken(String token) {
        return Jwts.parserBuilder().setSigningKey(KEY).build().parseClaimsJws(token);
    }
}
