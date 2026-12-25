package com.startupcrm.backend.conversation.dto;

import com.startupcrm.backend.conversation.ConversationStatus;

import jakarta.validation.constraints.Positive;

public record ConversationUpdateRequest(
		ConversationStatus status,
		@Positive Long assignedToUserId) {
}
