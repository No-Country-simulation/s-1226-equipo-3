package com.startupcrm.backend.conversation.dto;

import java.time.OffsetDateTime;

import com.startupcrm.backend.conversation.DeliveryStatus;
import com.startupcrm.backend.conversation.Direction;
import com.startupcrm.backend.conversation.Message;

public record MessageResponse(
		Long id,
		Long conversationId,
		Direction direction,
		String body,
		String providerMessageId,
		DeliveryStatus deliveryStatus,
		OffsetDateTime sentAt,
		OffsetDateTime receivedAt,
		OffsetDateTime createdAt) {

	public static MessageResponse from(Message message) {
		return new MessageResponse(
				message.getId(), message.getConversation().getId(), message.getDirection(), message.getBody(),
				message.getProviderMessageId(), message.getDeliveryStatus(), message.getSentAt(), message.getReceivedAt(), message.getCreatedAt());
	}
}
