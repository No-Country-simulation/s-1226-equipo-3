package com.startupcrm.backend.contact.dto;

import java.util.List;

import com.startupcrm.backend.contact.ContactType;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ContactCreateRequest(
		@NotBlank @Size(max = 80) String firstName,
		@Size(max = 80) String lastName,
		@Email @Size(max = 150) String email,
		@Size(max = 30) String phone,
		@Size(max = 150) String company,
		String notes,
		@NotNull ContactType type,
		@NotNull @Positive Long stageId,
		@Positive Long assignedToUserId,
		@Size(max = 50) List<@NotNull @Positive Long> tagIds) {
}
