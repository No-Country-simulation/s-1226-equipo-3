package com.startupcrm.backend.channel;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Mensaje saliente independiente de un proveedor o canal concreto.")
public record OutboundMessage(
		@Schema(description = "Dirección o identificador del destinatario.", example = "maria@example.com")
		@NotBlank String recipient,
		@Schema(description = "Contenido del mensaje.", example = "Hola, Maria. ¿Podemos coordinar una llamada?", minLength = 1)
		@NotBlank String content) {

	public OutboundMessage {
		if (recipient == null || recipient.isBlank()) {
			throw new IllegalArgumentException("recipient must not be blank");
		}
		if (content == null || content.isBlank()) {
			throw new IllegalArgumentException("content must not be blank");
		}
	}
}
