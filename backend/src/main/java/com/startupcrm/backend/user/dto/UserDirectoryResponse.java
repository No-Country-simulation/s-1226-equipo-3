package com.startupcrm.backend.user.dto;

public record UserDirectoryResponse(
		Long id,
		String fullName,
		String email,
		String role,
		boolean active) {

	public static UserDirectoryResponse from(com.startupcrm.backend.user.User user) {
		return new UserDirectoryResponse(
				user.getId(),
				user.getFullName(),
				user.getEmail(),
				user.getRole() == null ? null : user.getRole().name(),
				user.isActive());
	}
}
