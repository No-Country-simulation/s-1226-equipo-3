package com.startupcrm.backend.funnel.dto;

import java.time.OffsetDateTime;

import com.startupcrm.backend.funnel.FunnelStage;

public record FunnelStageResponse(
		Long id,
		String name,
		int position,
		boolean isWon,
		boolean isLost,
		boolean isActive,
		OffsetDateTime createdAt,
		OffsetDateTime updatedAt) {

	public static FunnelStageResponse from(FunnelStage stage) {
		return new FunnelStageResponse(
				stage.getId(),
				stage.getName(),
				stage.getPosition(),
				stage.isWon(),
				stage.isLost(),
				stage.isActive(),
				stage.getCreatedAt(),
				stage.getUpdatedAt());
	}
}
