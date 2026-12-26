package com.startupcrm.backend.task.dto;

import java.time.OffsetDateTime;

import com.startupcrm.backend.task.TaskOrigin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TaskCreateRequest(
		@NotBlank @Size(max = 200) String title,
		String description,
		@Positive Long contactId,
		@NotNull @Positive Long assignedToUserId,
		OffsetDateTime dueAt,
		OffsetDateTime reminderAt,
		String suggestedChannel,
		TaskOrigin origin,
		String ruleKey) {
}
