
package com.startupcrm.backend.task;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import com.jayway.jsonpath.JsonPath;
import com.startupcrm.backend.support.ApiIntegrationTestBase;
import com.startupcrm.backend.user.UserRepository;

class TaskControllerIntegrationTest extends ApiIntegrationTestBase {

    @Autowired
    private UserRepository users;

    @Test
    void dueReminderEndpointReturnsVisibleTasks() throws Exception {
        String admin = bearer(demoAdminToken());
        Long agentId = users.findWithCompanyByEmail(DEMO_AGENT).orElseThrow().getId();

        mockMvc.perform(post("/api/v1/tasks")
                        .header(HttpHeaders.AUTHORIZATION, admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Recordatorio vencido","assignedToUserId":%d,"reminderAt":"2020-01-01T14:00:00Z"}
                                """.formatted(agentId)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/reminders/due")
                        .header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void createsListsAndCompletesTenantTask() throws Exception {
        String admin = bearer(demoAdminToken());
        Long agentId = users.findWithCompanyByEmail(DEMO_AGENT).orElseThrow().getId();

        var created = mockMvc.perform(post("/api/v1/tasks")
                        .header(HttpHeaders.AUTHORIZATION, admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Llamar a Ana","description":"Confirmar propuesta","assignedToUserId":%d,"dueAt":"2027-01-10T15:00:00Z","reminderAt":"2027-01-10T14:00:00Z"}
                                """.formatted(agentId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Llamar a Ana"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.completedAt").doesNotExist())
                .andReturn();

        Long taskId = ((Number) JsonPath.read(
                created.getResponse().getContentAsString(), "$.id")).longValue();

        var listResult = mockMvc.perform(get("/api/v1/tasks?page=0&size=20")
                        .header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isOk())
                .andReturn();

        List<Number> listedTaskIds = JsonPath.read(
                listResult.getResponse().getContentAsString(), "$.content[*].id");

        assertTrue(
                listedTaskIds.stream().anyMatch(id -> id.longValue() == taskId),
                "La tarea creada debe aparecer en el listado");

        mockMvc.perform(patch("/api/v1/tasks/" + taskId + "/complete")
                        .header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.completedAt").isNotEmpty());

        mockMvc.perform(patch("/api/v1/tasks/" + taskId)
                        .header(HttpHeaders.AUTHORIZATION, admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"PENDING\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.completedAt").doesNotExist());
    }

    @Test
    void updatingTaskToCompletedSetsCompletedAt() throws Exception {
        String admin = bearer(demoAdminToken());
        Long agentId = users.findWithCompanyByEmail(DEMO_AGENT).orElseThrow().getId();

        var created = mockMvc.perform(post("/api/v1/tasks")
                        .header(HttpHeaders.AUTHORIZATION, admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Completar desde actualización","assignedToUserId":%d}
                                """.formatted(agentId)))
                .andExpect(status().isCreated())
                .andReturn();

        Long taskId = ((Number) JsonPath.read(
                created.getResponse().getContentAsString(), "$.id")).longValue();

        mockMvc.perform(patch("/api/v1/tasks/" + taskId)
                        .header(HttpHeaders.AUTHORIZATION, admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"COMPLETED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.completedAt").isNotEmpty());

        mockMvc.perform(patch("/api/v1/tasks/" + taskId)
                        .header(HttpHeaders.AUTHORIZATION, admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"CANCELLED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.completedAt").doesNotExist());
    }
}
