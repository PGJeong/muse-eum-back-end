package com.muse_eum.app.common.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.GrantedAuthority;

import java.security.Key;
import java.util.Date;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import com.muse_eum.app.common.enums.UserType;

@Component
public class JwtTokenProvider {

    @Value("${jwt.secret-key}")
    private String secretKeyString;

    @Value("${jwt.access-expire-time}")
    private long accessTokenValidityInMilliseconds;

    private Key secretKey;

    @PostConstruct
    protected void init() {
        this.secretKey = Keys.hmacShaKeyFor(secretKeyString.getBytes());
    }

    // 액세스 토큰 생성
    public String generateToken(String uuid, UserType role) {
        Claims claims = Jwts.claims();
        claims.put("uuid", uuid);
        claims.put("role", role);

        Date now = new Date();
        Date expiry = new Date(now.getTime() + accessTokenValidityInMilliseconds);

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
    }

    // 토큰에서 클레임 추출
    public Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // 토큰 유효성 검사
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(secretKey).build().parseClaimsJws(token);
            return true;
        } catch (SecurityException | MalformedJwtException | ExpiredJwtException |
                 UnsupportedJwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public List<GrantedAuthority> getAuthorities(UserType userType) {
        // 권한 이름 앞에 ROLE_ 접두어 붙이기 (Spring Security 규칙)
        String roleName = "ROLE_" + userType.name();

        // 단일 권한만 갖는 사용자에 대해 리스트로 래핑
        return Collections.singletonList(new SimpleGrantedAuthority(roleName));
    }
}
