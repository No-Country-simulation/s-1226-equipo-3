package com.startupcrm.backend.user.dto;

import com.startupcrm.backend.user.UserRole;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
		@Size(min = 1, max = 150) @Pattern(regexp = ".*\\S.*", message = "must not be blank") String fullName,
		UserRole role,
		Boolean active) {
}
