package com.startupcrm.backend.funnel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Campos editables de una etapa del funnel")
public record FunnelStageUpdateRequest(
		@Size(min = 1, max = 80) String name,
		@Positive Integer position,
		Boolean isWon,
		Boolean isLost,
		Boolean isActive) {

	@jakarta.validation.constraints.AssertTrue(message = "isWon and isLost cannot both be true")
	public boolean isValidTerminalFlags() {
		return !(Boolean.TRUE.equals(isWon) && Boolean.TRUE.equals(isLost));
	}
}
