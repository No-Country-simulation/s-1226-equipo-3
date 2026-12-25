package com.startupcrm.backend.config;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.startupcrm.backend.common.exception.ProblemResponse;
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
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.GlobalOpenApiCustomizer;

@Configuration
public class OpenApiConfiguration {

	@Bean
	OpenAPI startupCrmOpenApi() {
		Components components = new Components()
				.addSecuritySchemes("bearerAuth", new SecurityScheme()
						.type(SecurityScheme.Type.HTTP)
						.scheme("bearer")
						.bearerFormat("JWT"))
				.addExamples("ContactCreateRequestExample", new Example()
						.summary("Crear un lead")
						.value(Map.ofEntries(
								Map.entry("firstName", "Maria"),
								Map.entry("lastName", "Lopez"),
								Map.entry("email", "maria@example.com"),
								Map.entry("phone", "+5491112345678"),
								Map.entry("company", "Acme"),
								Map.entry("notes", "Interesada en el producto"),
								Map.entry("type", "LEAD"),
								Map.entry("stageId", 1),
								Map.entry("assignedToUserId", 2),
								Map.entry("tagIds", List.of(1)))))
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
								Map.entry("firstName", "Maria"),
								Map.entry("lastName", "Lopez"),
								Map.entry("stageId", 1),
								Map.entry("commercialStatus", "Nuevo"),
								Map.entry("assignedToUserId", 2),
								Map.entry("tags", List.of(Map.of("id", 1, "name", "Prioridad"))),
								Map.entry("createdAt", "2026-12-25T16:00:00Z"),
								Map.entry("updatedAt", "2026-12-25T16:00:00Z"))))
				.addExamples("ValidationErrorExample", new Example()
						.summary("Error de validación HTTP 400 (RFC 7807)")
						.value(Map.ofEntries(
								Map.entry("type", "about:blank"),
								Map.entry("title", "Bad Request"),
								Map.entry("status", 400),
								Map.entry("detail", "Request validation failed"),
								Map.entry("instance", "/ruta/ilustrativa/validacion"),
								Map.entry("code", "VALIDATION_ERROR"),
								Map.entry("errors", List.of(Map.of("field", "firstName", "message", "must not be blank"))),
								Map.entry("traceId", "7f3a1b2c4d5e6f70"))))
				.addExamples("NotFoundErrorExample", new Example()
						.summary("Recurso inexistente HTTP 404 (RFC 7807)")
						.value(Map.ofEntries(
								Map.entry("type", "about:blank"),
								Map.entry("title", "Not Found"),
								Map.entry("status", 404),
								Map.entry("detail", "Resource not found"),
								Map.entry("instance", "/ruta/ilustrativa/recurso-inexistente"),
								Map.entry("code", "RESOURCE_NOT_FOUND"),
								Map.entry("errors", List.of()),
								Map.entry("traceId", "7f3a1b2c4d5e6f70"))));

		OpenAPI openApi = new OpenAPI()
				.components(components)
				.info(new Info()
						.title("Startup CRM API")
						.version("v1")
						.description("API del MVP de Startup CRM (multi-tenant mínimo). "
								+ "Incluye autenticación, usuarios, etapas del funnel, etiquetas y contactos."));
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
		List.of(ContactCreateRequest.class, ContactUpdateRequest.class, ContactResponse.class, ProblemResponse.class)
				.forEach(type -> schemas.putAll(ModelConverters.getInstance().readAll(type)));
		// swagger-core maps @NotBlank and @Positive to inclusive zero bounds.
		for (String requestName : List.of("ContactCreateRequest", "ContactUpdateRequest")) {
			Schema<?> request = schemas.get(requestName);
			if (request == null || request.getProperties() == null) {
				continue;
			}
			Schema<?> firstName = (Schema<?>) request.getProperties().get("firstName");
			if (firstName != null) {
				firstName.setMinLength(1);
			}
			Schema<?> stageId = (Schema<?>) request.getProperties().get("stageId");
			if (stageId != null) {
				stageId.setMinimum(BigDecimal.ONE);
			}
			Schema<?> assignedToUserId = (Schema<?>) request.getProperties().get("assignedToUserId");
			if (assignedToUserId != null) {
				assignedToUserId.setMinimum(BigDecimal.ONE);
			}
		}
		return schemas;
	}
}
