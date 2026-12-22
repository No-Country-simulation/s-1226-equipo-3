package com.startupcrm.backend.contact.dto;

import java.util.List;

import com.startupcrm.backend.contact.ContactType;

public record ContactResponse(
		Long id,
		String fullName,
		String email,
		String phone,
		String company,
		String notes,
		ContactType type,
		Long funnelStageId,
		String commercialStatus,
		Long assignedToUserId,
		List<String> tags) {
}
