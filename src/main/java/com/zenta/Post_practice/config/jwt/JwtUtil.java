package com.zenta.Post_practice.config.jwt;

import com.zenta.Post_practice.entity.UserRoleEnum;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.util.Base64;
import java.util.Date;

@Component
public class JwtUtil {
    // 1. JWT 관련 상수
    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String AUTHORIZATION_KEY = "auth";
    public static final String BEARER_PREFIX = "Bearer ";

    // 2. 토큰 만료 시간
    private final long TOKEN_TIME = 60 * 60 * 1000L; // 60분 60초 1000ms

    // 3. 비밀 키 가져오기
    @Value("${jwt.secret.key}")
    private String secretKey;

    // 4. JWT 서명에 사용할 Key 객체
    private Key key;

    // 5. 서명 알고리즘 (HS256)
    private final SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HS256;

    // 6. 로깅을 위한 로거
    public static final Logger logger = LoggerFactory.getLogger(JwtUtil.class);

    // @PostConstruct : 객체 생성 후, 의존성 주입 후 실행되는 초기화 메소드
    @PostConstruct
    public void init() {
        // secretKey 디코딩
        byte[] keyBytes = Base64.getDecoder().decode(secretKey);

        // 디코딩된 바이트 배열 사용해 Key 객체 생성
        this.key = Keys.hmacShaKeyFor(keyBytes);
    }

    // 7. JWT 토큰 생성 메소드
    public String createToken(String email, UserRoleEnum role) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + TOKEN_TIME); // 만료 시간 계산

        return Jwts.builder()
                .setSubject(email) // 1. Subject (사용자 식별값 = email)
                .claim(AUTHORIZATION_KEY, role.name()) // 2. Claim (사용자 권한)
                .setIssuedAt(now) // 3. 발급 시간
                .setExpiration(expiryDate) // 4. 만료 시간
                .signWith(key, signatureAlgorithm) // 5. 서명 (암호화)
                .compact(); // 6. 문자열로 압축
     }

     // HTTP Header에서 Bearer 접두사 제거
    public String stripBearerPrefix(String bearerToken) {
        if (bearerToken != null && bearerToken.startsWith(BEARER_PREFIX)) {
            return bearerToken.substring(BEARER_PREFIX.length());
        }
        return null;
    }

    // 토큰 검증
    // @param token (Bearer가 제거된 순수 토큰)
    // @return 유효하면 true
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (SecurityException | MalformedJwtException e) {
            logger.error("Invalid JWT signature, 유효하지 않은 JWT 서명입니다.");
        } catch (ExpiredJwtException e) {
            logger.error("Expired JEW token, 만료된 JWT token 입니다.");
        } catch (UnsupportedJwtException e) {
            logger.error("Unsupported JWT token, 지원되지 않는 JWT 토큰 입니다.");
        } catch (IllegalArgumentException e) {
            logger.error("JWT claims is empty, 잘못된 JWT 토큰 입니다.");
        }
        return false;
    }

    // 토큰에서 Claims(정보) 본문 가져오기
    // @param token (Bearer가 제거된 순수 토큰(
    // @return Claims 객체
    public Claims getClaimsFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
