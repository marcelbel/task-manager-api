package taskmanager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import taskmanager.model.Task;
import taskmanager.model.TaskPriority;
import taskmanager.model.TaskStatus;
import taskmanager.repository.TaskRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TaskmanagerApplicationTests {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
    }

    @Test
    void contextLoads() {
    }

    @Test
    void shouldCreateTask() throws Exception {
        String request = """
                {
                  "title": "Prepare internship application",
                  "description": "Add README and tests",
                  "status": "IN_PROGRESS",
                  "priority": "HIGH"
                }
                """;

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.startsWith("/api/tasks/")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Prepare internship application"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    void shouldReturnBadRequestWhenTitleIsBlank() throws Exception {
        String request = """
                {
                  "title": " "
                }
                """;

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.title").value("Title is required"));
    }

    @Test
    void shouldReturnNotFoundForMissingTask() throws Exception {
        mockMvc.perform(get("/api/tasks/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Task with id 999 was not found"));
    }

    @Test
    void shouldDeleteTask() throws Exception {
        Task task = new Task();
        task.setTitle("Task to delete");
        task.setStatus(TaskStatus.TODO);
        Task savedTask = taskRepository.save(task);

        mockMvc.perform(delete("/api/tasks/" + savedTask.getId()))
                .andExpect(status().isNoContent());

        assertThat(taskRepository.existsById(savedTask.getId())).isFalse();
    }

    @Test
    void shouldSearchByTitleAndSortResults() throws Exception {
        Task javaTask = new Task();
        javaTask.setTitle("Learn Java");
        javaTask.setStatus(TaskStatus.TODO);
        javaTask.setPriority(TaskPriority.HIGH);
        taskRepository.save(javaTask);

        Task springTask = new Task();
        springTask.setTitle("Learn Spring Boot");
        springTask.setStatus(TaskStatus.IN_PROGRESS);
        springTask.setPriority(TaskPriority.MEDIUM);
        taskRepository.save(springTask);

        Task sqlTask = new Task();
        sqlTask.setTitle("Practice SQL");
        sqlTask.setStatus(TaskStatus.TODO);
        sqlTask.setPriority(TaskPriority.LOW);
        taskRepository.save(sqlTask);

        mockMvc.perform(get("/api/tasks")
                        .param("title", "learn")
                        .param("sortBy", "title")
                        .param("direction", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].title").value("Learn Spring Boot"))
                .andExpect(jsonPath("$.content[1].title").value("Learn Java"))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void shouldReturnPaginatedTasks() throws Exception {
        for (int i = 1; i <= 3; i++) {
            Task task = new Task();
            task.setTitle("Task " + i);
            task.setStatus(TaskStatus.TODO);
            task.setPriority(TaskPriority.MEDIUM);
            taskRepository.save(task);
        }

        mockMvc.perform(get("/api/tasks")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sortBy", "title")
                        .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].title").value("Task 1"))
                .andExpect(jsonPath("$.content[1].title").value("Task 2"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(false));
    }

    @Test
    void shouldReturnBadRequestForInvalidStatus() throws Exception {
        mockMvc.perform(get("/api/tasks")
                        .param("status", "WRONG"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request parameter validation failed"))
                .andExpect(jsonPath("$.validationErrors.status").value("Allowed values: TODO, IN_PROGRESS, DONE"));
    }

    @Test
    void shouldFilterTasksByPriority() throws Exception {
        Task highPriorityTask = new Task();
        highPriorityTask.setTitle("Fix production bug");
        highPriorityTask.setStatus(TaskStatus.TODO);
        highPriorityTask.setPriority(TaskPriority.HIGH);
        taskRepository.save(highPriorityTask);

        Task lowPriorityTask = new Task();
        lowPriorityTask.setTitle("Polish README");
        lowPriorityTask.setStatus(TaskStatus.TODO);
        lowPriorityTask.setPriority(TaskPriority.LOW);
        taskRepository.save(lowPriorityTask);

        mockMvc.perform(get("/api/tasks")
                        .param("priority", "HIGH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Fix production bug"))
                .andExpect(jsonPath("$.content[0].priority").value("HIGH"));
    }

    @Test
    void shouldReturnBadRequestForInvalidPriority() throws Exception {
        mockMvc.perform(get("/api/tasks")
                        .param("priority", "URGENT"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request parameter validation failed"))
                .andExpect(jsonPath("$.validationErrors.priority").value("Allowed values: LOW, MEDIUM, HIGH"));
    }

    @Test
    void shouldReturnBadRequestForInvalidSortBy() throws Exception {
        mockMvc.perform(get("/api/tasks")
                        .param("sortBy", "wrongField"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Task query validation failed"))
                .andExpect(jsonPath("$.validationErrors.sortBy").exists());
    }

    @Test
    void shouldReturnBadRequestForInvalidPagination() throws Exception {
        mockMvc.perform(get("/api/tasks")
                        .param("page", "-1")
                        .param("size", "100"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Task query validation failed"))
                .andExpect(jsonPath("$.validationErrors.page").value("Page must be greater than or equal to 0"))
                .andExpect(jsonPath("$.validationErrors.size").value("Size must be between 1 and 50"));
    }

    @Test
    void shouldReturnBadRequestForInvalidPageType() throws Exception {
        mockMvc.perform(get("/api/tasks")
                        .param("page", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request parameter validation failed"))
                .andExpect(jsonPath("$.validationErrors.page").value("Value must be a number"));
    }
}
