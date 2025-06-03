package tomasz.test.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import tomasz.test.config.interfaces.JwtConfig;

import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class JwtUtil {
    private final JwtConfig jwtConfig;

    public JwtUtil(JwtConfig jwtConfig) {
        this.jwtConfig = jwtConfig;
    }

    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = createClaimsMap(userDetails);
        return createToken(claims, userDetails.getUsername());
    }

    // T9 jedna rola funkcji
    private Map<String, Object> createClaimsMap(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", userDetails.getAuthorities());
        return claims;
    }

    // T9 jedna rola funkcji
    public boolean validateToken(String token) {
        if (token == null) {
            return false;
        }

        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            log.error("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }

    // T9 jedna rola funkcji
    private void parseToken(String token) {
        Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token.trim());
    }

//    public String extractUsername(String token) {
//        try {
//            return Jwts.parserBuilder()
//                    .setSigningKey(getSigningKey())
//                    .build()
//                    .parseClaimsJws(token.trim())
//                    .getBody()
//                    .getSubject();
//        } catch (Exception e) {
//            log.error("Error extracting username from token", e);
//            return null;
//        }
//    }

    // T9 jedna rola funkcji
    public String extractUsername(String token) {
        try {
            return extractUsernameFromToken(token);
        } catch (Exception e) {
            log.error("Error extracting username from token", e);
            return null;
        }
    }

    // T9 jedna rola funkcji
    private String extractUsernameFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token.trim())
                .getBody()
                .getSubject();
    }

    // T9 jedna rola funkcji
    private String createToken(Map<String, Object> claims, String subject) {
        Date now = getCurrentDate();
        Date expiration = calculateExpirationDate(now);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expiration)
                .signWith(getSigningKey())
                .compact();
    }

    // T9 jedna rola funkcji
    private Date getCurrentDate() {
        return new Date(System.currentTimeMillis());
    }

    // T9 jedna rola funkcji
    private Date calculateExpirationDate(Date issuedAt) {
        return new Date(issuedAt.getTime() + jwtConfig.getExpiration());
    }

    // T9 jedna rola funkcji
    private Key getSigningKey() {
        byte[] keyBytes = decodeSecret();
        return createSigningKey(keyBytes);
    }

    // T9 jedna rola funkcji
    private byte[] decodeSecret() {
        return Base64.getDecoder().decode(jwtConfig.getSecret());
    }

    // T9 jedna rola funkcji
    private Key createSigningKey(byte[] keyBytes) {
        return new SecretKeySpec(keyBytes, SignatureAlgorithm.HS256.getJcaName());
    }
}
