package com.startupcrm.backend.auth;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.startupcrm.backend.auth.dto.AuthResponse;
import com.startupcrm.backend.auth.dto.CompanySummary;
import com.startupcrm.backend.auth.dto.CurrentUserResponse;
import com.startupcrm.backend.auth.dto.LoginRequest;
import com.startupcrm.backend.auth.dto.RefreshResponse;
import com.startupcrm.backend.auth.dto.UserSummary;
import com.startupcrm.backend.company.Company;
import com.startupcrm.backend.company.CompanyRepository;
import com.startupcrm.backend.common.exception.ResourceNotFoundException;
import com.startupcrm.backend.user.User;
import com.startupcrm.backend.user.UserRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;

@Service
public class AuthService {

	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	private final UserRepository users;
	private final CompanyRepository companies;

	public AuthService(
			AuthenticationManager authenticationManager,
			JwtService jwtService,
			UserRepository users,
			CompanyRepository companies) {
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
		this.users = users;
		this.companies = companies;
	}

	public AuthResponse login(LoginRequest request) {
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(request.email(), request.password()));
		UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
		Company company = company(principal.companyId());

		String accessToken = jwtService.generateAccessToken(
				principal.id(), principal.companyId(), principal.role());
		String refreshToken = jwtService.generateRefreshToken(
				principal.id(), principal.companyId(), principal.role());

		return new AuthResponse(
				accessToken,
				refreshToken,
				jwtService.getAccessTtlSeconds(),
				userSummary(principal),
				companySummary(company));
	}

	public CurrentUserResponse me(UserPrincipal principal) {
		return new CurrentUserResponse(
				userSummary(principal),
				companySummary(company(principal.companyId())));
	}

	public RefreshResponse refresh(String refreshToken) {
		Claims claims;
		try {
			claims = jwtService.parse(refreshToken);
		} catch (JwtException | IllegalArgumentException exception) {
			throw new BadCredentialsException("Invalid refresh token");
		}

		if (!jwtService.isRefreshToken(claims)) {
			throw new BadCredentialsException("Invalid refresh token");
		}

		User user = users.findWithCompanyById(jwtService.getUserId(claims))
				.filter(User::isActive)
				.orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));
		if (!user.getCompany().getId().equals(jwtService.getCompanyId(claims))) {
			throw new BadCredentialsException("Invalid refresh token");
		}

		String accessToken = jwtService.generateAccessToken(
				user.getId(), jwtService.getCompanyId(claims), user.getRole());

		return new RefreshResponse(accessToken, jwtService.getAccessTtlSeconds());
	}

	public void logout() {
		// JWT stateless: the client discards its tokens. Revocation is a post-MVP task.
	}

	private Company company(Long companyId) {
		return companies.findById(companyId)
				.orElseThrow(() -> new ResourceNotFoundException("Company not found"));
	}

	private UserSummary userSummary(UserPrincipal principal) {
		return new UserSummary(
				principal.id(),
				principal.email(),
				principal.fullName(),
				principal.role());
	}

	private CompanySummary companySummary(Company company) {
		return new CompanySummary(
				company.getId(),
				company.getName(),
				company.getSlug(),
				company.getTimezone());
	}
}
