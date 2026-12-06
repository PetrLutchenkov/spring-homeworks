package ru.lutchenkov.taskmanager.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.lutchenkov.taskmanager.model.Task;
import ru.lutchenkov.taskmanager.model.TaskStatus;
import ru.lutchenkov.taskmanager.security.JwtService;
import ru.lutchenkov.taskmanager.security.SecurityConfig;
import ru.lutchenkov.taskmanager.service.TaskService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
@Import(SecurityConfig.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void shouldCreateTaskAndReturn201() throws Exception {
        Task createdTask = new Task();
        createdTask.setId(1L);
        createdTask.setTitle("Новая задача");
        createdTask.setDescription("Описание задачи");
        createdTask.setStatus(TaskStatus.TODO);

        when(taskService.createTask(any(Task.class))).thenReturn(createdTask);

        String requestJson = """
                {
                  "title": "Новая задача",
                  "description": "Описание задачи"
                }
                """;

        mockMvc.perform(post("/api/tasks")
                        .with(user("user").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Новая задача"))
                .andExpect(jsonPath("$.status").value("TODO"));
    }

    @Test
    void shouldReturn400WhenTitleIsBlank() throws Exception {
        String invalidJson = """
                {
                  "title": "",
                  "description": "Описание без заголовка"
                }
                """;
        mockMvc.perform(post("/api/tasks")
                        .with(user("user").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value("Ошибка валидации запроса"))
                .andExpect(jsonPath("$.validationErrors").isArray());
    }

    @Test
    void shouldReturn401WhenUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturn403WhenUserIsNotAdmin() throws Exception {
        mockMvc.perform(delete("/api/tasks/1")
                        .with(user("user").roles("USER")))
                .andExpect(status().isForbidden());
    }
}