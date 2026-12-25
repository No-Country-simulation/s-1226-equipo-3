package com.startupcrm.backend.funnel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear una etapa del funnel")
public record FunnelStageCreateRequest(
		@NotBlank @Size(max = 80) String name,
		@NotNull @Positive Integer position,
		Boolean isWon,
		Boolean isLost) {

	@jakarta.validation.constraints.AssertTrue(message = "isWon and isLost cannot both be true")
	public boolean isValidTerminalFlags() {
		return !(Boolean.TRUE.equals(isWon) && Boolean.TRUE.equals(isLost));
	}
}
