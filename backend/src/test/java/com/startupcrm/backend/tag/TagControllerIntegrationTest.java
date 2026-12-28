package com.startupcrm.backend.tag;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import com.jayway.jsonpath.JsonPath;
import com.startupcrm.backend.support.ApiIntegrationTestBase;

class TagControllerIntegrationTest extends ApiIntegrationTestBase {

	@Test
	void listAndSearchOnlyReturnCompanyTags() throws Exception {
		Tenant other = seedTenant("empresa-otra-tags", "admin@otra-tags.dev");
		String admin = bearer(demoAdminToken());

		mockMvc.perform(get("/api/v1/tags")
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalElements").value(4))
				.andExpect(jsonPath("$.content[0].name").value("Demo agendada"));

		mockMvc.perform(get("/api/v1/tags?q=prior")
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalElements").value(1))
				.andExpect(jsonPath("$.content[0].name").value("Prioridad"));

		mockMvc.perform(get("/api/v1/tags")
						.header(HttpHeaders.AUTHORIZATION, bearer(other.adminToken())))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalElements").value(1));
	}

	@Test
	void adminCreatesTagAgentIsForbiddenAndValidationApplies() throws Exception {
		String body = """
				{"name":"Urgente","color":"#00FFAA"}
				""";

		mockMvc.perform(post("/api/v1/tags")
						.header(HttpHeaders.AUTHORIZATION, bearer(demoAgentToken()))
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isForbidden());

		mockMvc.perform(post("/api/v1/tags")
						.header(HttpHeaders.AUTHORIZATION, bearer(demoAdminToken()))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"Sin color"}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.color").value("#2563EB"));

		mockMvc.perform(post("/api/v1/tags")
						.header(HttpHeaders.AUTHORIZATION, bearer(demoAdminToken()))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"Mala","color":"rojo"}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

		mockMvc.perform(post("/api/v1/tags")
						.header(HttpHeaders.AUTHORIZATION, bearer(demoAdminToken()))
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.name").value("Urgente"));
	}

	@Test
	void rejectsDuplicateNameAndUpdatesTag() throws Exception {
		String admin = bearer(demoAdminToken());

		mockMvc.perform(post("/api/v1/tags")
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"prioridad","color":"#123456"}
								"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("CONFLICT"));

		mockMvc.perform(patch("/api/v1/tags/1")
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"Prioridad alta","color":"#B91C1C"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Prioridad alta"))
				.andExpect(jsonPath("$.color").value("#B91C1C"));
	}

	@Test
	void crossTenantTagIsNotFoundAndDeleteRemovesTag() throws Exception {
		Tenant other = seedTenant("empresa-otra-tags-del", "admin@otra-tags-del.dev");
		String admin = bearer(demoAdminToken());

		mockMvc.perform(patch("/api/v1/tags/" + other.tagId())
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"Hack"}
								"""))
				.andExpect(status().isNotFound());

		mockMvc.perform(delete("/api/v1/tags/" + other.tagId())
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isNotFound());

		var created = mockMvc.perform(post("/api/v1/tags")
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"Temporal"}
								"""))
				.andExpect(status().isCreated())
				.andReturn();
		Long id = ((Number) JsonPath.read(created.getResponse().getContentAsString(), "$.id")).longValue();

		mockMvc.perform(delete("/api/v1/tags/" + id)
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/v1/tags?q=Temporal")
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalElements").value(0));
	}

	@Test
	void deleteRemovesAssociationsWithContacts() throws Exception {
		String admin = bearer(demoAdminToken());

		var created = mockMvc.perform(post("/api/v1/contacts")
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"firstName":"Ana","type":"LEAD","stageId":1,"tagIds":[1]}
								"""))
				.andExpect(status().isCreated())
				.andReturn();
		Long contactId = ((Number) JsonPath.read(created.getResponse().getContentAsString(), "$.id")).longValue();

		mockMvc.perform(delete("/api/v1/tags/1")
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/v1/contacts/" + contactId)
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tags.length()").value(0));
	}
}
