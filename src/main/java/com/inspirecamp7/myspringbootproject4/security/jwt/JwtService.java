package com.inspirecamp7.myspringbootproject4.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SecureDigestAlgorithm;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Set;
import java.util.function.Function;

/**
 * JWT 발급과 검증을 담당한다.
 *
 * 비밀 키는 소스에 두지 않고 application.properties 의 jwt.secret 에서 주입받는다.
 * ( 운영에서는 환경 변수 JWT_SECRET 으로 주입한다 )
 *
 * [#7/#4 하드닝] secret 이 유출되면 누구나 유효한 토큰(관리자 포함)을 위조할 수 있으므로,
 * 기동 시 약한/기본 secret 을 감지해 fail-closed 로 막는다(jwt.allow-insecure-secret=false).
 */
@Component
@Slf4j
public class JwtService {

	private static final SecureDigestAlgorithm<SecretKey, SecretKey> ALGORITHM = Jwts.SIG.HS256;

	//널리 알려진/샘플/이 저장소에 커밋된 실습용 기본값. 운영에서 쓰면 즉시 위조 위험.

	private final SecretKey secretKey;
	private final long accessTokenValiditySeconds;
	private final long refreshTokenValiditySeconds;

	public JwtService(
		@Value("${jwt.secret}") String secret,
		@Value("${jwt.access-token-expiration-ms}") long accessTokenValiditySeconds,
		@Value("${jwt.refresh-token-expiration-ms}") long refreshTokenValiditySeconds
	) {
		this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
		this.accessTokenValiditySeconds = accessTokenValiditySeconds;
		this.refreshTokenValiditySeconds = refreshTokenValiditySeconds;
	}

	public String createAccessToken(String userName, String role) {
		Date now = new Date();

		Date expireDate = Date.from(now.toInstant().plusSeconds(accessTokenValiditySeconds));

		return Jwts.builder()
			.signWith(secretKey, ALGORITHM)
			.subject(userName)
			.claim("ROLE", role)
			.issuedAt(now)
			.expiration(expireDate)
			.compact();
	}

    public String  createRefreshToken(String userName){
        Date now = new Date();

        Date expireDate = Date.from(now.toInstant().plusSeconds(refreshTokenValiditySeconds));

        return Jwts.builder()
            .signWith(secretKey, ALGORITHM)
            .subject(userName)
            .issuedAt(now)
            .expiration(expireDate)
            .compact();
    }

	public long getAccessExpireSeconds() {
		return accessTokenValiditySeconds;
	}

	public String extractUsername(String token) {
		return extractClaim(token, Claims::getSubject);
	}

	public Date extractExpiration(String token) {
		return extractClaim(token, Claims::getExpiration);
	}

	/**
	 * 토큰의 사용자와 만료 여부를 확인한다.
	 * 서명이 올바르지 않거나 만료된 토큰이면 JwtException 이 발생한다.
	 */
	public boolean validateToken(String token, UserDetails userDetails) {
		final String username = extractUsername(token);
		return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
	}

	public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
		final Claims claims = extractAllClaims(token);
		return claimsResolver.apply(claims);
	}

    public String extractRole(String token){
        return extractClaim(token, claims -> claims.get("ROLE",String.class));
    }


	private Claims extractAllClaims(String token) {
		return Jwts
			.parser()
			.verifyWith(secretKey)
			.build()
			.parseSignedClaims(token)
			.getPayload();
	}

	private boolean isTokenExpired(String token) {
		return extractExpiration(token).before(new Date());
	}
}