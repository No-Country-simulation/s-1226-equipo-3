package com.startupcrm.backend.funnel;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import com.jayway.jsonpath.JsonPath;
import com.startupcrm.backend.contact.Contact;
import com.startupcrm.backend.contact.ContactRepository;
import com.startupcrm.backend.contact.ContactType;
import com.startupcrm.backend.support.ApiIntegrationTestBase;
import com.startupcrm.backend.user.UserRepository;

class FunnelStageControllerIntegrationTest extends ApiIntegrationTestBase {

	@Autowired
	private UserRepository users;

	@Autowired
	private ContactRepository contacts;

	@Test
	void listReturnsSeededStagesOrderedByPosition() throws Exception {
		mockMvc.perform(get("/api/v1/funnel-stages")
						.header(HttpHeaders.AUTHORIZATION, bearer(demoAdminToken())))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(5))
				.andExpect(jsonPath("$[0].position").value(1))
				.andExpect(jsonPath("$[0].name").value("Nuevo"))
				.andExpect(jsonPath("$[4].isLost").value(true));
	}

	@Test
	void adminCreatesStageAndAgentIsForbidden() throws Exception {
		String body = """
				{"name":"Calificado","position":6,"isWon":false,"isLost":false}
				""";

		mockMvc.perform(post("/api/v1/funnel-stages")
						.header(HttpHeaders.AUTHORIZATION, bearer(demoAgentToken()))
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("FORBIDDEN"));

		mockMvc.perform(post("/api/v1/funnel-stages")
						.header(HttpHeaders.AUTHORIZATION, bearer(demoAdminToken()))
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.name").value("Calificado"))
				.andExpect(jsonPath("$.position").value(6))
				.andExpect(jsonPath("$.isActive").value(true));
	}

	@Test
	void rejectsDuplicateNamePositionAndConflictingTerminalFlags() throws Exception {
		String admin = bearer(demoAdminToken());

		mockMvc.perform(post("/api/v1/funnel-stages")
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"nuevo","position":6,"isWon":false,"isLost":false}
								"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("CONFLICT"));

		mockMvc.perform(post("/api/v1/funnel-stages")
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"Otra","position":1,"isWon":false,"isLost":false}
								"""))
				.andExpect(status().isConflict());

		mockMvc.perform(post("/api/v1/funnel-stages")
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"Otra","position":6,"isWon":true,"isLost":true}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
	}

	@Test
	void updateChangesFieldsAndValidatesUniqueness() throws Exception {
		String admin = bearer(demoAdminToken());

		mockMvc.perform(patch("/api/v1/funnel-stages/2")
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"En contacto","position":2,"isWon":true}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("En contacto"))
				.andExpect(jsonPath("$.isWon").value(true))
				.andExpect(jsonPath("$.isLost").value(false));

		mockMvc.perform(patch("/api/v1/funnel-stages/2")
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"Nuevo"}
								"""))
				.andExpect(status().isConflict());
	}

	@Test
	void deleteRequiresDestinationWhenStageHasContactsAndReassignsWhenProvided() throws Exception {
		String admin = bearer(demoAdminToken());
		Contact contact = new Contact();
		contact.setCompany(users.findWithCompanyByEmail(DEMO_ADMIN).orElseThrow().getCompany());
		contact.setFirstName("Ana");
		contact.setType(ContactType.LEAD);
		contact.setStage(stages.findById(1L).orElseThrow());
		contacts.saveAndFlush(contact);

		mockMvc.perform(delete("/api/v1/funnel-stages/1")
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("CONFLICT"));

		mockMvc.perform(patch("/api/v1/funnel-stages/1")
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"isActive":false}
								"""))
				.andExpect(status().isConflict());

		mockMvc.perform(delete("/api/v1/funnel-stages/1?moveContactsToStageId=2")
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isNoContent());

		assertThat(contacts.findById(contact.getId()).orElseThrow().getStage().getId()).isEqualTo(2L);
	}

	@Test
	void crossTenantStageIsNotFound() throws Exception {
		Tenant other = seedTenant("empresa-otra-funnel", "admin@otra-funnel.dev");
		String admin = bearer(demoAdminToken());

		mockMvc.perform(get("/api/v1/funnel-stages"))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(patch("/api/v1/funnel-stages/" + other.stageId())
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"Hack"}
								"""))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("NOT_FOUND"));

		mockMvc.perform(delete("/api/v1/funnel-stages/" + other.stageId())
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isNotFound());

		mockMvc.perform(get("/api/v1/funnel-stages")
						.header(HttpHeaders.AUTHORIZATION, bearer(other.adminToken())))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1));
	}

	@Test
	void createResponseCanBeParsedForFollowUpRequests() throws Exception {
		MvcResult created = mockMvc.perform(post("/api/v1/funnel-stages")
						.header(HttpHeaders.AUTHORIZATION, bearer(demoAdminToken()))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"Propuesta","position":7}
								"""))
				.andExpect(status().isCreated())
				.andReturn();
		Long id = ((Number) JsonPath.read(created.getResponse().getContentAsString(), "$.id")).longValue();

		mockMvc.perform(delete("/api/v1/funnel-stages/" + id)
						.header(HttpHeaders.AUTHORIZATION, bearer(demoAdminToken())))
				.andExpect(status().isNoContent());
	}
}
