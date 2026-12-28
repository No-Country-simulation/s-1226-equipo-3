package com.startupcrm.backend.auth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import com.jayway.jsonpath.JsonPath;
import com.startupcrm.backend.support.ApiIntegrationTestBase;
import com.startupcrm.backend.user.User;
import com.startupcrm.backend.user.UserRepository;

class AuthTenantBindingIntegrationTest extends ApiIntegrationTestBase {

	@Autowired
	private UserRepository users;

	@Test
	void accessAndRefreshTokensAreRejectedAfterUserMovesToAnotherCompany() throws Exception {
		String accessToken = demoAdminToken();
		var login = mockMvc.perform(post("/api/v1/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"%s","password":"Admin123!"}
								""".formatted(DEMO_ADMIN)))
				.andExpect(status().isOk())
				.andReturn();
		String refreshToken = JsonPath.read(login.getResponse().getContentAsString(), "$.refreshToken");

		seedTenant("empresa-token-reassigned", "admin@token-reassigned.dev");
		User admin = users.findWithCompanyByEmail(DEMO_ADMIN).orElseThrow();
		User otherAdmin = users.findWithCompanyByEmail("admin@token-reassigned.dev").orElseThrow();
		admin.setCompany(otherAdmin.getCompany());
		users.saveAndFlush(admin);

		mockMvc.perform(get("/api/v1/auth/me")
						.header(HttpHeaders.AUTHORIZATION, bearer(accessToken)))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("UNAUTHORIZED"));

		mockMvc.perform(post("/api/v1/auth/refresh")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"refreshToken":"%s"}
								""".formatted(refreshToken)))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
	}
}
