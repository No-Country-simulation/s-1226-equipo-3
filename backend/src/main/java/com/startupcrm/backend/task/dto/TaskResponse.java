package com.startupcrm.backend.task.dto;

import java.time.OffsetDateTime;

import com.startupcrm.backend.task.Task;
import com.startupcrm.backend.task.TaskStatus;

public record TaskResponse(
		Long id,
		String title,
		String description,
		Long contactId,
		Long assignedToUserId,
		Long createdByUserId,
		TaskStatus status,
		OffsetDateTime dueAt,
		OffsetDateTime reminderAt,
		OffsetDateTime completedAt,
		OffsetDateTime createdAt,
		OffsetDateTime updatedAt) {

	public static TaskResponse from(Task task) {
		return new TaskResponse(task.getId(), task.getTitle(), task.getDescription(),
				task.getContact() == null ? null : task.getContact().getId(), task.getAssignedTo().getId(),
				task.getCreatedBy().getId(), task.getStatus(), task.getDueAt(), task.getReminderAt(),
				task.getCompletedAt(), task.getCreatedAt(), task.getUpdatedAt());
	}
}
