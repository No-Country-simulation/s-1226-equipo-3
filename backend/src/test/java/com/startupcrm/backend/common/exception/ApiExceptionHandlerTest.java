package com.startupcrm.backend.common.exception;

import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.startupcrm.backend.contact.dto.ContactCreateRequest;

import jakarta.validation.Valid;

class ApiExceptionHandlerTest {

	private static LocalValidatorFactoryBean validator;
	private MockMvc mockMvc;

	@BeforeAll
	static void setUpValidator() {
		validator = new LocalValidatorFactoryBean();
		validator.afterPropertiesSet();
	}

	@AfterAll
	static void closeValidator() {
		validator.close();
	}

	@org.junit.jupiter.api.BeforeEach
	void setUpMockMvc() {
		mockMvc = MockMvcBuilders.standaloneSetup(new ValidationProbeController())
				.setControllerAdvice(new ApiExceptionHandler())
				.setValidator(validator)
				.build();
	}

	@Test
	void returnsConsistentFieldErrorsForInvalidContactPayload() throws Exception {
		mockMvc.perform(post("/test/contacts")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "firstName": "",
								  "email": "invalid",
								  "type": "LEAD",
								  "stageId": 0
								}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.instance").value("/test/contacts"))
				.andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
				.andExpect(jsonPath("$.traceId").isNotEmpty())
				.andExpect(jsonPath("$.errors[*].field", hasItems("firstName", "email", "stageId")));
	}

	@Test
	void returnsConsistentErrorForMalformedJson() throws Exception {
		mockMvc.perform(post("/test/contacts")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.instance").value("/test/contacts"))
				.andExpect(jsonPath("$.code").value("INVALID_REQUEST_BODY"));
	}

	@Test
	void returnsConsistentNotFoundResponse() throws Exception {
		mockMvc.perform(get("/test/contacts/42"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.instance").value("/test/contacts/42"))
				.andExpect(jsonPath("$.code").value("NOT_FOUND"))
				.andExpect(jsonPath("$.detail").value("Contact not found"));
	}

	@RestController
	static class ValidationProbeController {

		@PostMapping("/test/contacts")
		void create(@Valid @RequestBody ContactCreateRequest request) {
		}

		@GetMapping("/test/contacts/42")
		void missing() {
			throw new ResourceNotFoundException("Contact not found");
		}
	}
}
