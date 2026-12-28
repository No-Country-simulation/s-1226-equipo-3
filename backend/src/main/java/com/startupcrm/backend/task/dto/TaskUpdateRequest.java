package com.startupcrm.backend.task.dto;

import java.time.OffsetDateTime;

import com.startupcrm.backend.task.TaskOrigin;
import com.startupcrm.backend.task.TaskStatus;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TaskUpdateRequest(
		@Size(max = 200) String title,
		String description,
		@Positive Long contactId,
		@Positive Long assignedToUserId,
		OffsetDateTime dueAt,
		OffsetDateTime reminderAt,
		TaskStatus status,
		String suggestedChannel,
		TaskOrigin origin,
		String ruleKey) {
}
