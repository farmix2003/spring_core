package farmix.com.spring_core.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class MicroserviceTokenProvider {

    private final SecretKey secretKey;
    private final long expirationMs;
    private final String subject;

    public MicroserviceTokenProvider(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration-ms:3600000}") long expirationMs,
            @Value("${microservices.auth.subject:gym-crm-main-service}") String subject) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes());
        this.expirationMs = expirationMs;
        this.subject = subject;
    }

    public String generateServiceToken() {
        Date now = new Date();
        return Jwts.builder()
                .subject(subject)
                .claim("roles", "ROLE_SERVICE")
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationMs))
                .signWith(secretKey)
                .compact();
    }
}
