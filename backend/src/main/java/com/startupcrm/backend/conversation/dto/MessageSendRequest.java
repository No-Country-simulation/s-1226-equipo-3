package com.startupcrm.backend.conversation.dto;

import jakarta.validation.constraints.NotBlank;

public record MessageSendRequest(
		@NotBlank String body) {
}
