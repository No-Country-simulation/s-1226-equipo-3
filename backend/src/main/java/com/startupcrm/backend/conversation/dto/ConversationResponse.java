package com.startupcrm.backend.conversation.dto;

import java.time.OffsetDateTime;

import com.startupcrm.backend.conversation.Channel;
import com.startupcrm.backend.conversation.Conversation;
import com.startupcrm.backend.conversation.ConversationStatus;

public record ConversationResponse(
		Long id,
		Long contactId,
		String contactName,
		String contactType,
		String contactCompany,
		String contactStageName,
		String contactPhone,
		String contactEmail,
		Channel channel,
		ConversationStatus status,
		Long assignedToUserId,
		String assignedToName,
		OffsetDateTime lastMessageAt,
		OffsetDateTime createdAt) {

	public static ConversationResponse from(Conversation conversation) {
		var contact = conversation.getContact();
		return new ConversationResponse(
				conversation.getId(),
				contact.getId(),
				contact.getFirstName() + (contact.getLastName() == null ? "" : " " + contact.getLastName()),
				contact.getType() == null ? null : contact.getType().name(),
				contact.getCompanyName(),
				contact.getStage() == null ? null : contact.getStage().getName(),
				contact.getPhone(),
				contact.getEmail(),
				conversation.getChannel(),
				conversation.getStatus(),
				conversation.getAssignedTo() == null ? null : conversation.getAssignedTo().getId(),
				conversation.getAssignedTo() == null ? null : conversation.getAssignedTo().getFullName(),
				conversation.getLastMessageAt(),
				conversation.getCreatedAt());
	}
}
