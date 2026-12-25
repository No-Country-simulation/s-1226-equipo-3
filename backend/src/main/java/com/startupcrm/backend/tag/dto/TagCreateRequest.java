package com.startupcrm.backend.tag.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear una etiqueta")
public record TagCreateRequest(
		@NotBlank @Size(min = 1, max = 40) String name,
		@Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "must be a hex color like #2563EB") String color) {
}
