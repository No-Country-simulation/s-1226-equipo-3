package com.startupcrm.backend.support;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;
import com.startupcrm.backend.company.Company;
import com.startupcrm.backend.company.CompanyRepository;
import com.startupcrm.backend.funnel.FunnelStage;
import com.startupcrm.backend.funnel.FunnelStageRepository;
import com.startupcrm.backend.tag.Tag;
import com.startupcrm.backend.tag.TagRepository;
import com.startupcrm.backend.user.User;
import com.startupcrm.backend.user.UserRepository;
import com.startupcrm.backend.user.UserRole;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public abstract class ApiIntegrationTestBase {

	protected static final String DEMO_ADMIN = "admin@startupcrm.dev";
	protected static final String DEMO_AGENT = "agent@startupcrm.dev";

	@Autowired
	protected MockMvc mockMvc;

	@Autowired
	private CompanyRepository companies;

	@Autowired
	protected FunnelStageRepository stages;

	@Autowired
	private TagRepository tags;

	@Autowired
	private UserRepository users;

	@Autowired
	private PasswordEncoder passwordEncoder;

	protected String bearer(String token) {
		return "Bearer " + token;
	}

	protected String login(String email, String password) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"%s","password":"%s"}
								""".formatted(email, password)))
				.andExpect(status().isOk())
				.andReturn();
		return JsonPath.read(result.getResponse().getContentAsString(), "$.accessToken");
	}

	protected String demoAdminToken() throws Exception {
		return login(DEMO_ADMIN, "Admin123!");
	}

	protected String demoAgentToken() throws Exception {
		return login(DEMO_AGENT, "Agent123!");
	}

	protected Tenant seedTenant(String slug, String adminEmail) throws Exception {
		Company company = new Company();
		company.setName("Otra Empresa " + slug);
		company.setSlug(slug);
		company = companies.saveAndFlush(company);

		FunnelStage stage = new FunnelStage();
		stage.setCompany(company);
		stage.setName("Nuevo " + slug);
		stage.setPosition(1);
		stage = stages.saveAndFlush(stage);

		Tag tag = new Tag();
		tag.setCompany(company);
		tag.setName("VIP " + slug);
		tag.setColor("#112233");
		tag = tags.saveAndFlush(tag);

		User admin = new User();
		admin.setCompany(company);
		admin.setEmail(adminEmail);
		admin.setPasswordHash(passwordEncoder.encode("OtherAdmin123!"));
		admin.setFullName("Admin Otra Empresa");
		admin.setRole(UserRole.ADMIN);
		users.saveAndFlush(admin);

		return new Tenant(company.getId(), stage.getId(), tag.getId(), login(adminEmail, "OtherAdmin123!"));
	}

	protected record Tenant(Long companyId, Long stageId, Long tagId, String adminToken) {
	}
}
