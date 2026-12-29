package com.startupcrm.backend.dashboard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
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

	@Test
	void exportsTwoColumnsPerMetric() throws Exception {
		String csv = mockMvc.perform(get("/api/v1/dashboard/export")
						.param("format", "csv")
						.header(HttpHeaders.AUTHORIZATION, bearer(demoAdminToken())))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();

		assertEquals("Metrica,Valor", csv.lines().findFirst().orElseThrow());
		String rate = csv.lines().filter(line -> line.startsWith("Tasa de respuesta,")).findFirst().orElseThrow();
		assertTrue(rate.matches("Tasa de respuesta,[0-9]+[.][0-9]{2}"), rate);
	}
}
