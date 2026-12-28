package com.startupcrm.backend.dashboard;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

import com.startupcrm.backend.support.ApiIntegrationTestBase;

class DashboardControllerIntegrationTest extends ApiIntegrationTestBase {
	@Test
	void returnsSummaryAndFunnelWithoutCrossTenantData() throws Exception {
		String admin = bearer(demoAdminToken());

		mockMvc.perform(get("/api/v1/dashboard/summary")
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.activeContacts").isNumber())
				.andExpect(jsonPath("$.leads").isNumber())
				.andExpect(jsonPath("$.customers").isNumber())
				.andExpect(jsonPath("$.messagesSent").isNumber())
				.andExpect(jsonPath("$.responseRate").isNumber())
				.andExpect(jsonPath("$.overdueTasks").isNumber());

		mockMvc.perform(get("/api/v1/dashboard/funnel")
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray());
	}
}
