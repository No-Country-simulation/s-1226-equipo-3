package com.startupcrm.backend.export;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

import com.startupcrm.backend.support.ApiIntegrationTestBase;

class ContactExportControllerIntegrationTest extends ApiIntegrationTestBase {
	@Test
	void exportsContactsAsCsvForAdmin() throws Exception {
		mockMvc.perform(get("/api/v1/exports/contacts?format=csv")
						.header(HttpHeaders.AUTHORIZATION, bearer(demoAdminToken())))
				.andExpect(status().isOk())
				.andExpect(header().string(HttpHeaders.CONTENT_TYPE, "text/csv;charset=UTF-8"))
				.andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
						org.hamcrest.Matchers.startsWith("attachment; filename=contacts-")));
	}
}
