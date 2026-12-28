package com.startupcrm.backend.conversation.dto;

import com.startupcrm.backend.conversation.Channel;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ConversationCreateRequest(
		@NotNull @Positive Long contactId,
		@NotNull Channel channel) {
}
