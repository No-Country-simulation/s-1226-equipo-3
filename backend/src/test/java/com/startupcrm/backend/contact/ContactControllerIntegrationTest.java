package com.startupcrm.backend.contact;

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

import com.jayway.jsonpath.JsonPath;
import com.startupcrm.backend.support.ApiIntegrationTestBase;
import com.startupcrm.backend.user.UserRepository;

class ContactControllerIntegrationTest extends ApiIntegrationTestBase {

	@Autowired
	private UserRepository users;

	@Test
	void createReturnsComputedFullNameStatusAndTagSummaries() throws Exception {
		Long agentId = users.findWithCompanyByEmail(DEMO_AGENT).orElseThrow().getId();

		mockMvc.perform(post("/api/v1/contacts")
						.header(HttpHeaders.AUTHORIZATION, bearer(demoAgentToken()))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "firstName":"Ana",
								  "lastName":"Pérez",
								  "email":"ana@example.com",
								  "phone":"+51987654321",
								  "company":"Acme",
								  "notes":"Interesada",
								  "type":"LEAD",
								  "stageId":1,
								  "assignedToUserId":%d,
								  "tagIds":[1,2]
								}
								""".formatted(agentId)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.fullName").value("Ana Pérez"))
				.andExpect(jsonPath("$.firstName").value("Ana"))
				.andExpect(jsonPath("$.commercialStatus").value("Nuevo"))
				.andExpect(jsonPath("$.stageId").value(1))
				.andExpect(jsonPath("$.assignedToUserId").value(agentId))
				.andExpect(jsonPath("$.tags.length()").value(2))
				.andExpect(jsonPath("$.tags[0].id").isNumber())
				.andExpect(jsonPath("$.tags[0].name").isString())
				.andExpect(jsonPath("$.createdAt").isNotEmpty());
	}

	@Test
	void createRejectsCrossTenantStageTagAndAssignee() throws Exception {
		Tenant other = seedTenant("empresa-otra-contacts", "admin@otra-contacts.dev");
		String admin = bearer(demoAdminToken());

		mockMvc.perform(post("/api/v1/contacts")
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"firstName":"Ana","type":"LEAD","stageId":%d}
								""".formatted(other.stageId())))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("NOT_FOUND"));

		mockMvc.perform(post("/api/v1/contacts")
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"firstName":"Ana","type":"LEAD","stageId":1,"tagIds":[%d]}
								""".formatted(other.tagId())))
				.andExpect(status().isNotFound());

		mockMvc.perform(post("/api/v1/contacts")
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"firstName":"Ana","type":"LEAD","stageId":1,"assignedToUserId":999999}
								"""))
				.andExpect(status().isNotFound());
	}

	@Test
	void createRejectsDuplicateEmailAndPhone() throws Exception {
		String admin = bearer(demoAdminToken());
		String body = """
				{"firstName":"Ana","email":"ANA@example.com","phone":"+51987654321","type":"LEAD","stageId":1}
				""";

		mockMvc.perform(post("/api/v1/contacts")
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isCreated());

		mockMvc.perform(post("/api/v1/contacts")
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("CONFLICT"));
	}

	@Test
	void listCombinesFiltersPaginationAndSort() throws Exception {
		String admin = bearer(demoAdminToken());
		Long agentId = users.findWithCompanyByEmail(DEMO_AGENT).orElseThrow().getId();

		createContact("Ana", "Pérez", "ana.filtro@example.com", "+51987000001", "LEAD", 1, agentId, "[1]");
		createContact("Beto", "Gómez", "beto.filtro@example.com", "+51987000002", "CUSTOMER", 2, null, "[2]");
		createContact("Ana", "López", "ana2.filtro@example.com", "+51987000003", "LEAD", 1, null, "[]");

		mockMvc.perform(get("/api/v1/contacts?q=Ana&type=LEAD&stageId=1&tagId=1&assignedTo=%d&page=0&size=10"
						.formatted(agentId))
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalElements").value(1))
				.andExpect(jsonPath("$.content[0].email").value("ana.filtro@example.com"))
				.andExpect(jsonPath("$.content[0].tags[0].name").value("Prioridad"));

		mockMvc.perform(get("/api/v1/contacts?type=CUSTOMER&size=1&page=0&sort=firstName,asc")
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalElements").value(1))
				.andExpect(jsonPath("$.content[0].firstName").value("Beto"));

		mockMvc.perform(get("/api/v1/contacts?sort=passwordHash,asc")
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
	}

	@Test
	void getAndPatchUpdateOnlyProvidedFieldsAndReplaceTags() throws Exception {
		String admin = bearer(demoAdminToken());
		String created = createContact("Ana", "Pérez", "ana.patch@example.com", "+51987000011", "LEAD", 1, null, "[1]");
		Long id = ((Number) JsonPath.read(created, "$.id")).longValue();

		mockMvc.perform(get("/api/v1/contacts/" + id)
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.fullName").value("Ana Pérez"));

		mockMvc.perform(patch("/api/v1/contacts/" + id)
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"lastName":"Gómez","type":"CUSTOMER","stageId":2,"tagIds":[2]}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.fullName").value("Ana Gómez"))
				.andExpect(jsonPath("$.type").value("CUSTOMER"))
				.andExpect(jsonPath("$.commercialStatus").value("Contactado"))
				.andExpect(jsonPath("$.tags.length()").value(1))
				.andExpect(jsonPath("$.tags[0].id").value(2))
				.andExpect(jsonPath("$.email").value("ana.patch@example.com"));
	}

	@Test
	void softDeleteHidesContactAndFreesEmailAndPhone() throws Exception {
		String admin = bearer(demoAdminToken());
		String created = createContact("Ana", "Pérez", "ana.delete@example.com", "+51987000022", "LEAD", 1, null, "[]");
		Long id = ((Number) JsonPath.read(created, "$.id")).longValue();

		mockMvc.perform(delete("/api/v1/contacts/" + id)
						.header(HttpHeaders.AUTHORIZATION, bearer(demoAgentToken())))
				.andExpect(status().isForbidden());

		mockMvc.perform(delete("/api/v1/contacts/" + id)
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/v1/contacts/" + id)
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isNotFound());

		mockMvc.perform(get("/api/v1/contacts?q=ana.delete@example.com")
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalElements").value(0));

		mockMvc.perform(post("/api/v1/contacts")
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"firstName":"Nueva","email":"ana.delete@example.com","phone":"+51987000022","type":"LEAD","stageId":1}
								"""))
				.andExpect(status().isCreated());
	}

	@Test
	void addAndRemoveTagsIsTenantScopedAndIdempotent() throws Exception {
		String admin = bearer(demoAdminToken());
		String created = createContact("Ana", "Tags", "ana.tags@example.com", "+51987000033", "LEAD", 1, null, "[]");
		Long id = ((Number) JsonPath.read(created, "$.id")).longValue();

		mockMvc.perform(post("/api/v1/contacts/" + id + "/tags")
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"tagIds\":[1,1,2]}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tags.length()").value(2));

		mockMvc.perform(post("/api/v1/contacts/" + id + "/tags")
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"tagIds\":[1]}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tags.length()").value(2));

		Tenant other = seedTenant("empresa-otra-contact-tags", "admin@otra-contact-tags.dev");
		mockMvc.perform(post("/api/v1/contacts/" + id + "/tags")
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"tagIds\":[%d]}".formatted(other.tagId())))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("NOT_FOUND"));

		mockMvc.perform(delete("/api/v1/contacts/" + id + "/tags/1")
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/v1/contacts/" + id)
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tags.length()").value(1))
				.andExpect(jsonPath("$.tags[0].id").value(2));

		mockMvc.perform(delete("/api/v1/contacts/" + id + "/tags/" + other.tagId())
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isNotFound());
	}

	@Test
	void addTagsRejectsEmptyListAndInvalidTag() throws Exception {
		String admin = bearer(demoAdminToken());
		String created = createContact("Ana", "Tags", "ana.tags.validation@example.com", "+51987000034", "LEAD", 1, null, "[]");
		Long id = ((Number) JsonPath.read(created, "$.id")).longValue();

		mockMvc.perform(post("/api/v1/contacts/" + id + "/tags")
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"tagIds\":[]}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

		mockMvc.perform(post("/api/v1/contacts/" + id + "/tags")
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"tagIds\":[999999]}"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("NOT_FOUND"));
	}

	@Test
	void crossTenantContactIsNotFound() throws Exception {
		Tenant other = seedTenant("empresa-otra-contact-get", "admin@otra-contact-get.dev");
		String admin = bearer(demoAdminToken());
		String body = """
				{"firstName":"Externa","type":"LEAD","stageId":%d}
				""".formatted(other.stageId());
		var created = mockMvc.perform(post("/api/v1/contacts")
						.header(HttpHeaders.AUTHORIZATION, bearer(other.adminToken()))
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isCreated())
				.andReturn();
		Long id = ((Number) JsonPath.read(created.getResponse().getContentAsString(), "$.id")).longValue();

		mockMvc.perform(get("/api/v1/contacts/" + id)
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isNotFound());

		mockMvc.perform(patch("/api/v1/contacts/" + id)
						.header(HttpHeaders.AUTHORIZATION, admin)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"firstName":"Hack"}
								"""))
				.andExpect(status().isNotFound());

		mockMvc.perform(delete("/api/v1/contacts/" + id)
						.header(HttpHeaders.AUTHORIZATION, admin))
				.andExpect(status().isNotFound());
	}

	private String createContact(
			String firstName,
			String lastName,
			String email,
			String phone,
			String type,
			int stageId,
			Long assignedTo,
			String tagIds) throws Exception {
		String assignee = assignedTo == null ? "null" : String.valueOf(assignedTo);
		return mockMvc.perform(post("/api/v1/contacts")
						.header(HttpHeaders.AUTHORIZATION, bearer(demoAdminToken()))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "firstName":"%s",
								  "lastName":"%s",
								  "email":"%s",
								  "phone":"%s",
								  "type":"%s",
								  "stageId":%d,
								  "assignedToUserId":%s,
								  "tagIds":%s
								}
								""".formatted(firstName, lastName, email, phone, type, stageId, assignee, tagIds)))
				.andExpect(status().isCreated())
				.andReturn()
				.getResponse()
				.getContentAsString();
	}
}
