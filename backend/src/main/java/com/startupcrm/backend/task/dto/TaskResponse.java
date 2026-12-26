package com.startupcrm.backend.task.dto;

import java.time.OffsetDateTime;

import com.startupcrm.backend.task.Task;
import com.startupcrm.backend.task.TaskOrigin;
import com.startupcrm.backend.task.TaskStatus;

public record TaskResponse(
		Long id,
		String title,
		String description,
		Long contactId,
		String contactName,
		String contactCompany,
		String contactType,
		String contactStageName,
		Long assignedToUserId,
		String assignedToName,
		Long createdByUserId,
		TaskStatus status,
		OffsetDateTime dueAt,
		OffsetDateTime reminderAt,
		OffsetDateTime completedAt,
		OffsetDateTime createdAt,
		OffsetDateTime updatedAt,
		String suggestedChannel,
		TaskOrigin origin,
		String ruleKey,
		Boolean overdue,
		Boolean hasConversation) {

	public static TaskResponse from(Task task) {
		var contact = task.getContact();
		String contactName = null;
		String contactCompany = null;
		String contactType = null;
		String contactStageName = null;
		if (contact != null) {
			contactName = contact.getFirstName() + (contact.getLastName() == null ? "" : " " + contact.getLastName());
			contactCompany = contact.getCompanyName();
			contactType = contact.getType() == null ? null : contact.getType().name();
			contactStageName = contact.getStage() == null ? null : contact.getStage().getName();
		}

		Boolean overdue = null;
		if (task.getDueAt() != null && task.getStatus() == TaskStatus.PENDING) {
			overdue = task.getDueAt().isBefore(java.time.OffsetDateTime.now());
		}

		return new TaskResponse(
				task.getId(),
				task.getTitle(),
				task.getDescription(),
				contact == null ? null : contact.getId(),
				contactName,
				contactCompany,
				contactType,
				contactStageName,
				task.getAssignedTo().getId(),
				task.getAssignedTo().getFullName(),
				task.getCreatedBy().getId(),
				task.getStatus(),
				task.getDueAt(),
				task.getReminderAt(),
				task.getCompletedAt(),
				task.getCreatedAt(),
				task.getUpdatedAt(),
				task.getSuggestedChannel(),
				task.getOrigin(),
				task.getRuleKey(),
				overdue,
				null);
	}
}
