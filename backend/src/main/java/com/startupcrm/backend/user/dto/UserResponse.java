package com.startupcrm.backend.user.dto;

import java.time.OffsetDateTime;

import com.startupcrm.backend.user.User;
import com.startupcrm.backend.user.UserRole;

public record UserResponse(
		Long id,
		String email,
		String fullName,
		UserRole role,
		boolean active,
		OffsetDateTime createdAt,
		OffsetDateTime updatedAt) {

	public static UserResponse from(User user) {
		return new UserResponse(
				user.getId(),
				user.getEmail(),
				user.getFullName(),
				user.getRole(),
				user.isActive(),
				user.getCreatedAt(),
				user.getUpdatedAt());
	}
}
