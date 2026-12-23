package com.startupcrm.backend.auth;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import com.startupcrm.backend.user.UserRole;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	public static final String TYPE_ACCESS = "access";
	public static final String TYPE_REFRESH = "refresh";

	private final JwtProperties properties;
	private final SecretKey key;

	public JwtService(JwtProperties properties) {
		this.properties = properties;
		this.key = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
	}

	public String generateAccessToken(Long userId, Long companyId, UserRole role) {
		return generate(userId, companyId, role, TYPE_ACCESS, Duration.ofMinutes(properties.accessTtlMinutes()));
	}

	public String generateRefreshToken(Long userId, Long companyId, UserRole role) {
		return generate(userId, companyId, role, TYPE_REFRESH, Duration.ofDays(properties.refreshTtlDays()));
	}

	private String generate(Long userId, Long companyId, UserRole role, String type, Duration ttl) {
		Instant now = Instant.now();
		return Jwts.builder()
				.subject(String.valueOf(userId))
				.claim("companyId", companyId)
				.claim("role", role.name())
				.claim("type", type)
				.issuedAt(Date.from(now))
				.expiration(Date.from(now.plus(ttl)))
				.signWith(key)
				.compact();
	}

	public Claims parse(String token) {
		return Jwts.parser()
				.verifyWith(key)
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}

	public long getUserId(Claims claims) {
		return Long.parseLong(claims.getSubject());
	}

	public long getCompanyId(Claims claims) {
		return ((Number) claims.get("companyId")).longValue();
	}

	public String getRole(Claims claims) {
		return claims.get("role", String.class);
	}

	public String getType(Claims claims) {
		return claims.get("type", String.class);
	}

	public boolean isAccessToken(Claims claims) {
		return TYPE_ACCESS.equals(getType(claims));
	}

	public boolean isRefreshToken(Claims claims) {
		return TYPE_REFRESH.equals(getType(claims));
	}

	public long getAccessTtlSeconds() {
		return Duration.ofMinutes(properties.accessTtlMinutes()).toSeconds();
	}
}
