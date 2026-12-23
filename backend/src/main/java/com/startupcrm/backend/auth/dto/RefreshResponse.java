package com.startupcrm.backend.auth.dto;

public record RefreshResponse(String accessToken, long expiresIn) {
}
