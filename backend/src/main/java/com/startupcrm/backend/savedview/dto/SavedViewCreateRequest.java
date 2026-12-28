package com.startupcrm.backend.savedview.dto;

import java.util.Map;

import com.startupcrm.backend.savedview.SavedViewModule;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SavedViewCreateRequest(
		@NotBlank @Size(max = 150) String name,
		@NotNull SavedViewModule module,
		@NotNull Map<String, Object> filters,
		boolean isShared) {
}
