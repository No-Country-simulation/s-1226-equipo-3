package com.startupcrm.backend.conversation.dto;

import java.time.OffsetDateTime;

import com.startupcrm.backend.conversation.Channel;
import com.startupcrm.backend.conversation.Conversation;
import com.startupcrm.backend.conversation.ConversationStatus;

public record ConversationResponse(
		Long id,
		Long contactId,
		String contactName,
		Channel channel,
		ConversationStatus status,
		Long assignedToUserId,
		OffsetDateTime lastMessageAt,
		OffsetDateTime createdAt) {

	public static ConversationResponse from(Conversation conversation) {
		return new ConversationResponse(
				conversation.getId(),
				conversation.getContact().getId(),
				conversation.getContact().getFirstName() + (conversation.getContact().getLastName() == null ? "" : " " + conversation.getContact().getLastName()),
				conversation.getChannel(),
				conversation.getStatus(),
				conversation.getAssignedTo() == null ? null : conversation.getAssignedTo().getId(),
				conversation.getLastMessageAt(),
				conversation.getCreatedAt());
	}
}
