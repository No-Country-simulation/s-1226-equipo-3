package com.startupcrm.backend.user;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;
import com.startupcrm.backend.company.Company;
import com.startupcrm.backend.company.CompanyRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UserControllerIntegrationTest {

	private static final String ADMIN_EMAIL = "admin@startupcrm.dev";
	private static final String ADMIN_PASSWORD = "Admin123!";
	private static final String AGENT_EMAIL = "agent@startupcrm.dev";
	private static final String AGENT_PASSWORD = "Agent123!";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserRepository users;

	@Autowired
	private CompanyRepository companies;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Test
	void adminCanListUsers() throws Exception {
		mockMvc.perform(get("/api/v1/users")
						.header(HttpHeaders.AUTHORIZATION, bearer(adminToken())))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray())
				.andExpect(jsonPath("$.page").value(0))
				.andExpect(jsonPath("$.size").value(20));
	}

	@Test
	void agentCannotListUsers() throws Exception {
		mockMvc.perform(get("/api/v1/users")
						.header(HttpHeaders.AUTHORIZATION, bearer(agentToken())))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("FORBIDDEN"));
	}

	@Test
	void adminCanCreateUpdateAndDeactivateUser() throws Exception {
		String email = "test-" + UUID.randomUUID() + "@startupcrm.dev";
		String adminToken = adminToken();

		MvcResult created = mockMvc.perform(post("/api/v1/users")
						.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"%s","fullName":"Test User","password":"Test123!","role":"AGENT"}
								""".formatted(email)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.email").value(email))
				.andExpect(jsonPath("$.role").value("AGENT"))
				.andReturn();

		long userId = ((Number) JsonPath.read(created.getResponse().getContentAsString(), "$.id")).longValue();

		mockMvc.perform(patch("/api/v1/users/{id}", userId)
						.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"fullName":"Test User Updated","role":"ADMIN"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.fullName").value("Test User Updated"))
				.andExpect(jsonPath("$.role").value("ADMIN"));

		mockMvc.perform(delete("/api/v1/users/{id}", userId)
						.header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/v1/users")
						.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
						.param("search", email))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].active").value(false));
	}

	@Test
	void duplicateEmailReturnsConflict() throws Exception {
		String email = "duplicate-" + UUID.randomUUID() + "@startupcrm.dev";
		String adminToken = adminToken();
		String payload = """
				{"email":"%s","fullName":"Duplicate User","password":"Test123!","role":"AGENT"}
				""".formatted(email);

		mockMvc.perform(post("/api/v1/users")
						.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
						.contentType(MediaType.APPLICATION_JSON)
						.content(payload))
				.andExpect(status().isCreated());

		mockMvc.perform(post("/api/v1/users")
						.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
						.contentType(MediaType.APPLICATION_JSON)
						.content(payload))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("CONFLICT"));
	}

	@Test
	void cannotDemoteLastAdmin() throws Exception {
		Tokens admin = login(ADMIN_EMAIL, ADMIN_PASSWORD);

		mockMvc.perform(patch("/api/v1/users/{id}", admin.userId())
						.header(HttpHeaders.AUTHORIZATION, bearer(admin.accessToken()))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"role":"AGENT"}
								"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("CONFLICT"));
	}

	@Test
	void cannotEditUserFromAnotherCompany() throws Exception {
		Company otherCompany = new Company();
		otherCompany.setName("Other Company");
		otherCompany.setSlug("other-" + UUID.randomUUID());
		otherCompany.setTimezone("UTC");
		companies.save(otherCompany);

		User outsider = new User();
		outsider.setCompany(otherCompany);
		outsider.setEmail("outsider-" + UUID.randomUUID() + "@example.com");
		outsider.setPasswordHash(passwordEncoder.encode("Test123!"));
		outsider.setFullName("Outsider");
		outsider.setRole(UserRole.AGENT);
		users.save(outsider);

		mockMvc.perform(patch("/api/v1/users/{id}", outsider.getId())
						.header(HttpHeaders.AUTHORIZATION, bearer(adminToken()))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"fullName":"Hacked"}
								"""))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("NOT_FOUND"));
	}

	private String adminToken() throws Exception {
		return login(ADMIN_EMAIL, ADMIN_PASSWORD).accessToken();
	}

	private String agentToken() throws Exception {
		return login(AGENT_EMAIL, AGENT_PASSWORD).accessToken();
	}

	private Tokens login(String email, String password) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"%s","password":"%s"}
								""".formatted(email, password)))
				.andExpect(status().isOk())
				.andReturn();

		String body = result.getResponse().getContentAsString();
		return new Tokens(
				JsonPath.read(body, "$.accessToken"),
				JsonPath.read(body, "$.refreshToken"),
				((Number) JsonPath.read(body, "$.user.id")).longValue());
	}

	private String bearer(String token) {
		return "Bearer " + token;
	}

	private record Tokens(String accessToken, String refreshToken, long userId) {
	}
}
