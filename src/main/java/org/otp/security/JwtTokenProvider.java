package org.otp.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.otp.model.User;
import org.otp.util.ConfigUtils;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;
import java.util.Properties;
import java.util.UUID;

@Slf4j
@Component
public class JwtTokenProvider {

    private final String SECRET_KEY;
    private final int EXPIRE_TIME;

    public JwtTokenProvider() {
        log.debug("Инициализация JwtTokenProvider");
        Properties config = ConfigUtils.loadConfig("token.properties");
        this.SECRET_KEY = config.getProperty("token.secret_key");
        this.EXPIRE_TIME = Integer.parseInt(config.getProperty("token.expire_time"));
        log.info("JWT провайдер инициализирован, expire_time={} ms", EXPIRE_TIME);
    }

    public String generateToken(User user) {
        log.info("Генерация токена для {}", user.getLogin());
        byte[] apiKeySecretBytes = Base64.getDecoder().decode(SECRET_KEY);
        SecretKey signingKey = Keys.hmacShaKeyFor(apiKeySecretBytes);

        long nowMillis = System.currentTimeMillis();
        Date now = new Date(nowMillis);
        Date exp = new Date(nowMillis + EXPIRE_TIME);

        return Jwts.builder().id(UUID.randomUUID().toString())
                .claim("userId", user.getId())
                .claim("role", user.getUserRole())
                .claim("login", user.getLogin())
                .issuedAt(now)
                .expiration(exp)
                .signWith(signingKey)
                .compact();
    }

    public Claims decodeJWT(String jwt) {
        SecretKey key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(SECRET_KEY));
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(jwt)
                .getPayload();
    }

    public boolean validateToken(String token) {
        log.info("Валидация токена {}", token);
        try {
            decodeJWT(token);
            return true;
        }
        catch (Exception e) {
            return false;
        }
    }

    public Long getUserIdFromToken(String token) {
        return decodeJWT(token).get("userId", Long.class);
    }

    public String getLoginFromToken(String token) {
        return decodeJWT(token).get("login", String.class);
    }

    public String getRoleFromToken(String token) {
        return decodeJWT(token).get("role", String.class);
    }
}
