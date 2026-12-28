package com.startupcrm.backend.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SwaggerAccessIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void swaggerUiAndApiDocsArePublic() throws Exception {
		mockMvc.perform(get("/swagger-ui.html"))
				.andExpect(status().is3xxRedirection());

		mockMvc.perform(get("/swagger-ui/index.html"))
				.andExpect(status().isOk());

		mockMvc.perform(get("/v3/api-docs/swagger-config"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.url").value("/v3/api-docs"));

		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.info.title").value("Startup CRM API"))
				.andExpect(jsonPath("$.paths['/api/v1/contacts']").exists())
				.andExpect(jsonPath("$.paths['/api/v1/funnel-stages']").exists())
				.andExpect(jsonPath("$.paths['/api/v1/tags']").exists());
	}

	@Test
	void manyAcceptLanguageLocalesDoNotBreakDocsAccess() throws Exception {
		String locales = "es-ES,es,en-US,en,pt-BR,pt,fr-FR,fr,de-DE,de,it-IT,it,ja";

		mockMvc.perform(get("/swagger-ui/index.html").header(HttpHeaders.ACCEPT_LANGUAGE, locales))
				.andExpect(status().isOk());

		mockMvc.perform(get("/v3/api-docs").header(HttpHeaders.ACCEPT_LANGUAGE, locales))
				.andExpect(status().isOk());
	}

	@Test
	void errorDispatchIsNotSecured() throws Exception {
		mockMvc.perform(get("/error"))
				.andExpect(status().is5xxServerError());

		mockMvc.perform(get("/favicon.ico"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("NOT_FOUND"));
	}
}
