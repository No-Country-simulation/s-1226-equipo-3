package com.startupcrm.backend.auth;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.startupcrm.backend.auth.dto.AuthResponse;
import com.startupcrm.backend.auth.dto.CurrentUserResponse;
import com.startupcrm.backend.auth.dto.LoginRequest;
import com.startupcrm.backend.auth.dto.RefreshResponse;
import com.startupcrm.backend.auth.dto.RefreshTokenRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Auth")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/login")
	@Operation(summary = "Inicia sesión y devuelve access + refresh token")
	public AuthResponse login(@Valid @RequestBody LoginRequest request) {
		return authService.login(request);
	}

	@GetMapping("/me")
	@Operation(summary = "Usuario y empresa autenticados")
	@SecurityRequirement(name = "bearerAuth")
	public CurrentUserResponse me(@AuthenticationPrincipal UserPrincipal principal) {
		return authService.me(principal);
	}

	@PostMapping("/refresh")
	@Operation(summary = "Renueva el access token")
	public RefreshResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
		return authService.refresh(request.refreshToken());
	}

	@PostMapping("/logout")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Cierra sesión (cliente descarta los tokens)")
	@SecurityRequirement(name = "bearerAuth")
	public void logout() {
		authService.logout();
	}
}
