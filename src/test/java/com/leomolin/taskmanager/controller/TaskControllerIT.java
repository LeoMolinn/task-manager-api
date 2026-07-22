package com.leomolin.taskmanager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.leomolin.taskmanager.dto.auth.AuthResponse;
import com.leomolin.taskmanager.dto.auth.RegisterRequest;
import com.leomolin.taskmanager.dto.task.TaskRequest;
import com.leomolin.taskmanager.model.enums.TaskPriority;
import com.leomolin.taskmanager.model.enums.TaskStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerIT {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void tasks_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void fullCrudFlow_forAuthenticatedUser() throws Exception {
        String token = registerAndGetToken();

        // Create
        TaskRequest create = new TaskRequest("Write tests", "Cover the service layer",
                TaskStatus.IN_PROGRESS, TaskPriority.HIGH, LocalDate.of(2026, 12, 31));
        MvcResult created = mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(create)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Write tests"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andReturn();

        long taskId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        // List
        mockMvc.perform(get("/api/tasks")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value((int) taskId));

        // Get by id
        mockMvc.perform(get("/api/tasks/" + taskId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value((int) taskId));

        // Update
        TaskRequest update = new TaskRequest("Write tests (done)", "All green",
                TaskStatus.DONE, TaskPriority.MEDIUM, null);
        mockMvc.perform(put("/api/tasks/" + taskId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Write tests (done)"))
                .andExpect(jsonPath("$.status").value("DONE"));

        // Delete
        mockMvc.perform(delete("/api/tasks/" + taskId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        // Confirm gone
        mockMvc.perform(get("/api/tasks/" + taskId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_withBlankTitle_returns400() throws Exception {
        String token = registerAndGetToken();
        TaskRequest invalid = new TaskRequest("   ", "no title", null, null, null);

        mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("title"));
    }

    @Test
    void user_cannotAccessAnotherUsersTask() throws Exception {
        String ownerToken = registerAndGetToken();
        String otherToken = registerAndGetToken();

        // Owner creates a task
        TaskRequest create = new TaskRequest("Private task", "secret", null, null, null);
        MvcResult created = mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(create)))
                .andExpect(status().isCreated())
                .andReturn();
        long taskId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        // Another user must not see it (scoped 404, not 403 leak)
        mockMvc.perform(get("/api/tasks/" + taskId)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound());

        // And the other user's list is empty
        mockMvc.perform(get("/api/tasks")
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    /**
     * Registers a brand-new user with a unique email and returns the issued JWT.
     */
    private String registerAndGetToken() throws Exception {
        String email = "user-" + UUID.randomUUID() + "@example.com";
        RegisterRequest register = new RegisterRequest("Test User", email, "password123");
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isCreated())
                .andReturn();
        AuthResponse response = objectMapper.readValue(
                result.getResponse().getContentAsString(), AuthResponse.class);
        return response.token();
    }
}
