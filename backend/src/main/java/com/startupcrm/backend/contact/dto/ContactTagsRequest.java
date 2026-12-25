package com.startupcrm.backend.contact.dto;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ContactTagsRequest(
		@NotEmpty @Size(max = 50) List<@NotNull @Positive Long> tagIds) {
}
