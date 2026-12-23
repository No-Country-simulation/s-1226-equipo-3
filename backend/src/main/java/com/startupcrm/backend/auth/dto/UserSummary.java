package com.startupcrm.backend.auth.dto;

import com.startupcrm.backend.user.UserRole;

public record UserSummary(Long id, String email, String fullName, UserRole role) {
}
