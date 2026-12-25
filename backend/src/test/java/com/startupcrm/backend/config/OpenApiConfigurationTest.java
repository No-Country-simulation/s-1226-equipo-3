package com.startupcrm.backend.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.media.Schema;

class OpenApiConfigurationTest {

	@Test
	void describesTheStartupCrmApi() {
		OpenAPI openApi = new OpenApiConfiguration().startupCrmOpenApi();

		assertThat(openApi.getInfo().getTitle()).isEqualTo("Startup CRM API");
		assertThat(openApi.getInfo().getVersion()).isEqualTo("v1");
		assertThat(openApi.getComponents().getSecuritySchemes()).containsKey("bearerAuth");
		assertThat(openApi.getComponents().getSchemas())
				.containsKeys("ContactCreateRequest", "ContactUpdateRequest", "ContactResponse", "ProblemResponse");
		assertThat(openApi.getComponents().getExamples())
				.containsKeys(
						"ContactCreateRequestExample",
						"ContactResponseExample",
						"ValidationErrorExample",
						"NotFoundErrorExample");
		Schema<?> createRequest = openApi.getComponents().getSchemas().get("ContactCreateRequest");
		assertThat(createRequest.getRequired()).contains("firstName", "type", "stageId");
		assertThat(((Schema<?>) createRequest.getProperties().get("firstName")).getMinLength()).isEqualTo(1);
		assertThat(((Schema<?>) createRequest.getProperties().get("firstName")).getMaxLength()).isEqualTo(80);
		assertThat(((Schema<?>) createRequest.getProperties().get("stageId")).getMinimum()).hasToString("1");

		OpenAPI generatedDocument = new OpenAPI().components(new Components());
		new OpenApiConfiguration().contactContractSchemasCustomizer().customise(generatedDocument);
		assertThat(generatedDocument.getComponents().getSchemas())
				.containsKeys("ContactCreateRequest", "ContactUpdateRequest", "ContactResponse", "ProblemResponse");
	}
}
