package com.startupcrm.backend.auth.dto;

public record CurrentUserResponse(UserSummary user, CompanySummary company) {
}
