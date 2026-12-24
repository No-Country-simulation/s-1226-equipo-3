package com.startupcrm.backend.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.startupcrm.backend.user.UserRole;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;

class JwtServiceTest {

	private static final String SECRET = "test-secret-that-is-long-enough-for-hmac-sha-256";

	private final JwtService jwtService = new JwtService(new JwtProperties(SECRET, 60, 30));

	@Test
	void generatesAndParsesAccessToken() {
		String token = jwtService.generateAccessToken(7L, 3L, UserRole.ADMIN);

		Claims claims = jwtService.parse(token);

		assertThat(jwtService.getUserId(claims)).isEqualTo(7L);
		assertThat(jwtService.getCompanyId(claims)).isEqualTo(3L);
		assertThat(jwtService.getRole(claims)).isEqualTo("ADMIN");
		assertThat(jwtService.isAccessToken(claims)).isTrue();
		assertThat(jwtService.isRefreshToken(claims)).isFalse();
	}

	@Test
	void distinguishesRefreshToken() {
		Claims claims = jwtService.parse(jwtService.generateRefreshToken(7L, 3L, UserRole.AGENT));

		assertThat(jwtService.isRefreshToken(claims)).isTrue();
		assertThat(jwtService.isAccessToken(claims)).isFalse();
	}

	@Test
	void rejectsExpiredToken() {
		JwtService expired = new JwtService(new JwtProperties(SECRET, -1, -1));
		String token = expired.generateAccessToken(1L, 1L, UserRole.AGENT);

		assertThatThrownBy(() -> expired.parse(token))
				.isInstanceOf(ExpiredJwtException.class);
	}

	@Test
	void rejectsTokenSignedWithAnotherSecret() {
		JwtService other = new JwtService(new JwtProperties(
				"another-secret-that-is-long-enough-for-hmac-sha-256", 60, 30));
		String token = other.generateAccessToken(1L, 1L, UserRole.AGENT);

		assertThatThrownBy(() -> jwtService.parse(token))
				.isInstanceOf(SignatureException.class);
	}
}
