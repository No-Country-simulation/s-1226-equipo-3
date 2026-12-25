package com.startupcrm.backend.channel;

import java.util.Objects;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resultado devuelto por un proveedor. ACCEPTED indica aceptación del proveedor, no entrega confirmada.")
public record ProviderResponse(
		ChannelType channel,
		ProviderStatus status,
		String providerMessageId,
		String errorMessage) {

	public ProviderResponse {
		Objects.requireNonNull(channel, "channel must not be null");
		Objects.requireNonNull(status, "status must not be null");

		if (status == ProviderStatus.ACCEPTED) {
			if (providerMessageId == null || providerMessageId.isBlank() || errorMessage != null) {
				throw new IllegalArgumentException("Accepted responses require an id and no error message");
			}
		} else if (providerMessageId != null || errorMessage == null || errorMessage.isBlank()) {
			throw new IllegalArgumentException("Rejected responses require an error message and no provider id");
		}
	}

	public static ProviderResponse accepted(ChannelType channel, String providerMessageId) {
		return new ProviderResponse(channel, ProviderStatus.ACCEPTED, providerMessageId, null);
	}

	public static ProviderResponse rejected(ChannelType channel, String errorMessage) {
		return new ProviderResponse(channel, ProviderStatus.REJECTED, null, errorMessage);
	}
}
