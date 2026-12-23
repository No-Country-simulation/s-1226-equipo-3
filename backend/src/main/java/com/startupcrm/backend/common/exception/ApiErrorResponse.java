package com.startupcrm.backend.common.exception;

import java.time.Instant;
import java.util.Map;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "ApiErrorResponse", description = "Formato de error producido por el manejador global de excepciones.")
public record ApiErrorResponse(
		@Schema(description = "Instante UTC en que se produjo el error.", example = "2026-12-23T12:00:00Z")
		Instant timestamp,
		@Schema(description = "Código HTTP.", example = "400")
		int status,
		@Schema(description = "Texto del estado HTTP.", example = "Bad Request")
		String error,
		@Schema(description = "Descripción breve del error.", example = "Request validation failed")
		String message,
		@Schema(description = "Ruta solicitada.", example = "/api/contacts")
		String path,
		@Schema(description = "Errores de validación por campo; vacío para JSON inválido o recurso inexistente.")
		Map<String, String> validationErrors) {
}
