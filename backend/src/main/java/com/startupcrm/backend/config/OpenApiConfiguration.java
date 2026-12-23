package com.startupcrm.backend.config;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.startupcrm.backend.common.exception.ApiErrorResponse;
import com.startupcrm.backend.contact.dto.ContactCreateRequest;
import com.startupcrm.backend.contact.dto.ContactResponse;
import com.startupcrm.backend.contact.dto.ContactUpdateRequest;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Schema;
import org.springdoc.core.customizers.GlobalOpenApiCustomizer;

@Configuration
public class OpenApiConfiguration {

	@Bean
	OpenAPI startupCrmOpenApi() {
		Components components = new Components()
				.addExamples("ContactCreateRequestExample", new Example()
						.summary("Crear un lead")
						.value(Map.ofEntries(
								Map.entry("fullName", "Maria Lopez"),
								Map.entry("email", "maria@example.com"),
								Map.entry("phone", "+5491112345678"),
								Map.entry("company", "Acme"),
								Map.entry("notes", "Interesada en el producto"),
								Map.entry("type", "LEAD"),
								Map.entry("funnelStageId", 1),
								Map.entry("assignedToUserId", 2),
								Map.entry("tags", List.of("startup")))))
				.addExamples("ContactResponseExample", new Example()
						.summary("Contacto en seguimiento")
						.value(Map.ofEntries(
								Map.entry("id", 42),
								Map.entry("fullName", "Maria Lopez"),
								Map.entry("email", "maria@example.com"),
								Map.entry("phone", "+5491112345678"),
								Map.entry("company", "Acme"),
								Map.entry("notes", "Interesada en el producto"),
								Map.entry("type", "LEAD"),
								Map.entry("funnelStageId", 1),
								Map.entry("commercialStatus", "En seguimiento"),
								Map.entry("assignedToUserId", 2),
								Map.entry("tags", List.of("startup")))))
				.addExamples("ValidationErrorExample", new Example()
						.summary("Error de validación HTTP 400")
						.value(Map.of(
								"timestamp", "2026-12-23T12:00:00Z",
								"status", 400,
								"error", "Bad Request",
								"message", "Request validation failed",
								"path", "/ruta/ilustrativa/validacion",
								"validationErrors", Map.of("fullName", "must not be blank"))))
				.addExamples("NotFoundErrorExample", new Example()
						.summary("Recurso inexistente HTTP 404")
						.value(Map.of(
								"timestamp", "2026-12-23T12:00:00Z",
								"status", 404,
								"error", "Not Found",
								"message", "Contact not found",
								"path", "/ruta/ilustrativa/recurso-inexistente",
								"validationErrors", Map.of())));

		OpenAPI openApi = new OpenAPI()
				.components(components)
				.info(new Info()
						.title("Startup CRM API")
						.version("v1")
						.description("Backend de un CRM omnicanal para startups y equipos comerciales pequeños. "
								+ "Esta versión documenta los contratos disponibles. "
								+ "Las rutas de negocio aún no están implementadas; no se publican endpoints ficticios."));
		contractSchemas().forEach(components::addSchemas);
		return openApi;
	}

	@Bean
	GlobalOpenApiCustomizer contactContractSchemasCustomizer() {
		return openApi -> {
			Components components = openApi.getComponents();
			if (components == null) {
				components = new Components();
				openApi.setComponents(components);
			}
			contractSchemas().forEach(components::addSchemas);
		};
	}

	private Map<String, Schema> contractSchemas() {
		Map<String, Schema> schemas = new LinkedHashMap<>();
		List.of(ContactCreateRequest.class, ContactUpdateRequest.class, ContactResponse.class, ApiErrorResponse.class)
				.forEach(type -> schemas.putAll(ModelConverters.getInstance().readAll(type)));
		// swagger-core maps @NotBlank and @Positive to inclusive zero bounds.
		for (String requestName : List.of("ContactCreateRequest", "ContactUpdateRequest")) {
			Schema<?> request = schemas.get(requestName);
			((Schema<?>) request.getProperties().get("fullName")).setMinLength(1);
			((Schema<?>) request.getProperties().get("funnelStageId")).setMinimum(BigDecimal.ONE);
			((Schema<?>) request.getProperties().get("assignedToUserId")).setMinimum(BigDecimal.ONE);
		}
		return schemas;
	}
}
