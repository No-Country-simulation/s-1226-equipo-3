package com.startupcrm.backend.savedview;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import com.startupcrm.backend.support.ApiIntegrationTestBase;

class SavedViewControllerIntegrationTest extends ApiIntegrationTestBase {
	@Test
	void createsAndListsSavedView() throws Exception {
		String admin = bearer(demoAdminToken());

		mockMvc.perform(post("/api/v1/saved-views")
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
							{"name":"Leads calientes","module":"CONTACTS","filters":{"type":"LEAD","stageId":2,"tagId":1},"isShared":true}
							"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.name").value("Leads calientes"))
				.andExpect(jsonPath("$.module").value("CONTACTS"));

		mockMvc.perform(get("/api/v1/saved-views?module=CONTACTS")
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].name").value("Leads calientes"))
				.andExpect(jsonPath("$[0].filters.type").value("LEAD"))
				.andExpect(jsonPath("$[0].filters.stageId").value(2))
				.andExpect(jsonPath("$[0].filters.tagId").value(1));
	}
}
