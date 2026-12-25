package com.startupcrm.backend.contact.dto;

import java.time.OffsetDateTime;
import java.util.List;

import com.startupcrm.backend.contact.Contact;
import com.startupcrm.backend.contact.ContactType;

public record ContactResponse(
		Long id,
		String firstName,
		String lastName,
		String fullName,
		String email,
		String phone,
		String company,
		String notes,
		ContactType type,
		Long stageId,
		String commercialStatus,
		Long assignedToUserId,
		List<TagSummary> tags,
		OffsetDateTime createdAt,
		OffsetDateTime updatedAt) {

	public static ContactResponse from(Contact contact, List<TagSummary> tags) {
		String firstName = contact.getFirstName();
		String lastName = contact.getLastName();
		String fullName = lastName == null || lastName.isBlank()
				? firstName
				: firstName + " " + lastName;
		return new ContactResponse(
				contact.getId(),
				firstName,
				lastName,
				fullName,
				contact.getEmail(),
				contact.getPhone(),
				contact.getCompanyName(),
				contact.getNotes(),
				contact.getType(),
				contact.getStage().getId(),
				contact.getStage().getName(),
				contact.getAssignedTo() == null ? null : contact.getAssignedTo().getId(),
				tags == null ? List.of() : tags,
				contact.getCreatedAt(),
				contact.getUpdatedAt());
	}
}
