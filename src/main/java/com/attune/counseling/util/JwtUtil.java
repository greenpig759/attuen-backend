package com.attune.counseling.util;


import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SecurityException;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

@Slf4j // 로그 기록
@Component // Bean으로 등록
public class JwtUtil {
    // 토큰 생성/검사 담당

    // application.yml 파일에서 지정한 값들을 가져온다
    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.access_token_validity_time}")
    private Long accessTokenValidityTime;

    @Value("${jwt.refresh_token_validity_time}")
    private Long refreshTokenValidityTime;

    // JWT 전용 key 객체
    private SecretKey key;

    // 스프링부트 실행시 실행되는 초기화 메서드
    // 만든 비밀키를 바이트로 쪼개서 JWT 전용 Key 객체로 변환
    @PostConstruct
    public void init() {
        byte[] keyBytes = Base64.getDecoder().decode(secretKey);
        this.key = Keys.hmacShaKeyFor(keyBytes);
    }

    // 엑세스 토큰 발급 메서드
    public String createAccessToken(Long id, String role) {
        Date now = new Date();
        Date validityDate = new Date(now.getTime() + accessTokenValidityTime);

        return Jwts.builder()
                .subject(String.valueOf(id))             // 해당 토큰의 주인(jwt의 표준 데이터)
                .claim("role", role)     // 토큰 주인의 권한(마음대로 추가할 수 있는 데이터)
                .issuedAt(now)              // 언제 만들어진 토큰인가
                .expiration(validityDate)   // 언제 만료될 토큰인가
                .signWith(key)              // 비밀키를 사용하여 서명
                .compact();                 // 프론트엔드에게 줄 수 있는 형태로 변환(Base64URL 인코딩)
    }

    // 리프레시 토큰 발급 메서드
    public String createRefreshToken(Long id, String role) {
        Date now = new Date();
        Date validityDate = new Date(now.getTime() + refreshTokenValidityTime);

        return Jwts.builder()
                .subject(String.valueOf(id))
                .claim("role", role)
                .issuedAt(now)
                .expiration(validityDate)
                .signWith(key)
                .compact();
    }

    // 토큰 내부의 이메일 추출
    public Long getIdFromToken(String token) {
        String subject = Jwts.parser()
                .verifyWith(key)            // 서명을 시크릿 키로 다시 검증
                .build()                    // parser 실행
                .parseSignedClaims(token)   // token을 parser, 해당 서명의 유효함과 유효기간 여부를 검사
                .getPayload()               // 토큰에 들어있던 payload를 꺼낸다
                .getSubject();              // payload에서 이메일 정보가 들어있던 subject를 꺼낸다

        return Long.valueOf(subject);
    }

    // 해당 토큰의 진위 여부 판별
    public boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
            return true;
        } catch (SecurityException | MalformedJwtException e) {
            log.error("잘못된 JWT 서명입니다");
        } catch (ExpiredJwtException e) {
            log.error("만료된 토큰입니다");
        } catch (UnsupportedJwtException e) {
            log.error("지원되지 않는 JWT 토큰입니다");
        } catch (IllegalArgumentException e) {
            log.error("JWT 토큰이 잘못되었습니다");
        }
        return false;
    }
}
