package com.example.postservice.util;

import com.example.postservice.domain.CustomUserDetails;
import com.example.postservice.property.JwtProperty;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.time.Duration;
import java.util.Base64;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import javax.crypto.SecretKey;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

    private final JwtProperty jwtProperty;
    private final RedisTemplate<String, Object> redisTemplate;
    private final SecretKey secretKey;
    private final String ACCESS_PREFIX = "access:";
    private final String REFRESH_PREFIX = "refresh:";
    private final String BLACKLIST_PREFIX = "blacklist:";

    private final long ONE_TIME_TOKEN_EXPIRATION = 1000 * 60;

    public JwtUtil(JwtProperty jwtProperty, RedisTemplate<String, Object> redisTemplate) {
        this.jwtProperty = jwtProperty;
        this.redisTemplate = redisTemplate;
        String base64Key = Base64.getEncoder().encodeToString(jwtProperty.getSecretKey().getBytes());
        this.secretKey = Keys.hmacShaKeyFor(base64Key.getBytes());
    }

    // Access Token 생성
    public String generateAccessToken(CustomUserDetails userDetails) {
        String accessToken = Jwts.builder()
                .subject(userDetails.getEmail())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtProperty.getExpiredTime()))
                .signWith(secretKey)
                .claim("userDetails", userDetails)
                .compact();

        redisTemplate.opsForValue()
                .set(ACCESS_PREFIX + userDetails.getEmail(), accessToken, jwtProperty.getExpiredTime(),
                        TimeUnit.MILLISECONDS);

        return accessToken;
    }

    public String generateOneTimeToken(String serviceName) {
        return Jwts.builder()
                .subject("internal")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + ONE_TIME_TOKEN_EXPIRATION))
                .signWith(secretKey)
                .claims(Map.of(
                        "type", "one-time",
                        "service", serviceName)
                ).compact();
    }

    // Refresh Token 생성 및 Redis 저장
    public String generateRefreshToken(CustomUserDetails userDetails) {
        String refreshToken = Jwts.builder()
                .subject(userDetails.getEmail())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtProperty.getRefreshExpiredTime()))
                .signWith(secretKey)
                .claim("userDetails", userDetails)
                .compact();

        // Redis에 Refresh Token 저장
        redisTemplate.opsForValue()
                .set(REFRESH_PREFIX + userDetails.getEmail(), refreshToken,
                        jwtProperty.getRefreshExpiredTime(),
                        TimeUnit.MILLISECONDS);

        return refreshToken;
    }

    // 토큰에서 사용자 이름 추출
    public String extractUsername(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    // 토큰에서 사용자 이름 추출
    public Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // 토큰 유효성 확인
    public boolean isValidToken(String token) {
        try {
            Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // Access Token 가져오기
    public String getAccessToken(String username) {
        return (String) redisTemplate.opsForValue().get(ACCESS_PREFIX + username);
    }

    // Refresh Token 가져오기
    public String getRefreshToken(String username) {
        return (String) redisTemplate.opsForValue().get(REFRESH_PREFIX + username);
    }

    // Refresh Token 검증
    public boolean validateRefreshToken(String username, String refreshToken) {
        String storedToken = (String) redisTemplate.opsForValue().get(REFRESH_PREFIX + username);
        return storedToken != null && storedToken.equals(refreshToken) && isValidToken(refreshToken);
    }

    public void blacklistAccessToken(String accessToken) {
        String key = BLACKLIST_PREFIX + accessToken;
        long expirationTime = this.getRemainingExpiration(accessToken);

        redisTemplate.opsForValue().set(key, "logout", Duration.ofMillis(expirationTime));
    }

    // Access Token이 블랙리스트에 있는지 확인
    public boolean isAccessTokenInBlacklist(String accessToken) {
        String key = BLACKLIST_PREFIX + accessToken;
        return redisTemplate.hasKey(key); // Redis에 키가 존재 여부 확인
    }

    // Access Token 삭제
    public void deleteAccessToken(String username) {
        redisTemplate.delete(ACCESS_PREFIX + username);
    }

    // Refresh Token 삭제
    public void deleteRefreshToken(String username) {
        redisTemplate.delete(REFRESH_PREFIX + username);
    }

    // Access Token의 남은 유효 기간 계산
    private long getRemainingExpiration(String accessToken) {
        Claims claims = this.extractClaims(accessToken);

        return claims.getExpiration().getTime() - System.currentTimeMillis();
    }


}
