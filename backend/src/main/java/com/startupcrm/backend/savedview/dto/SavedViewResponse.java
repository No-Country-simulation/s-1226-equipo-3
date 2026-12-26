package com.startupcrm.backend.savedview.dto;

import java.time.OffsetDateTime;
import java.util.Map;

import com.startupcrm.backend.savedview.SavedView;
import com.startupcrm.backend.savedview.SavedViewModule;

public record SavedViewResponse(
		Long id,
		Long userId,
		String name,
		SavedViewModule module,
		Map<String, Object> filters,
		boolean isShared,
		OffsetDateTime createdAt,
		OffsetDateTime updatedAt) {

	public static SavedViewResponse from(SavedView view, Map<String, Object> filters) {
		return new SavedViewResponse(view.getId(), view.getUser().getId(), view.getName(), view.getModule(),
				filters, view.isShared(), view.getCreatedAt(), view.getUpdatedAt());
	}
}
