package taskmanager.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import taskmanager.dto.TaskRequest;
import taskmanager.exception.InvalidTaskQueryException;
import taskmanager.exception.TaskNotFoundException;
import taskmanager.model.Task;
import taskmanager.model.TaskPriority;
import taskmanager.model.TaskStatus;
import taskmanager.repository.TaskRepository;
import taskmanager.repository.TaskSpecifications;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Service
public class TaskService {
    private static final int MAX_PAGE_SIZE = 50;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "title",
            "status",
            "priority",
            "dueDate",
            "createdAt",
            "updatedAt"
    );

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Page<Task> getAllTasks(TaskStatus status, TaskPriority priority, String title,
                                  String sortBy, String direction, int page, int size) {
        validateQueryParameters(sortBy, direction, page, size);
        Sort sort = buildSort(sortBy, direction);
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        return taskRepository.findAll(
                TaskSpecifications.hasStatus(status)
                        .and(TaskSpecifications.hasPriority(priority))
                        .and(TaskSpecifications.titleContains(title)),
                pageRequest
        );
    }

    public Task getTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    public Task createTask(TaskRequest request) {
        Task task = new Task();
        applyRequest(task, request);
        return taskRepository.save(task);
    }

    public Task updateTask(Long id, TaskRequest updatedTask) {
        Task task = getTaskById(id);
        applyRequest(task, updatedTask);

        return taskRepository.save(task);
    }

    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        taskRepository.deleteById(id);
    }

    private void applyRequest(Task task, TaskRequest request) {
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus() != null ? request.getStatus() : TaskStatus.TODO);
        task.setPriority(request.getPriority() != null ? request.getPriority() : TaskPriority.MEDIUM);
        task.setDueDate(request.getDueDate());
    }

    private Sort buildSort(String sortBy, String direction) {
        String field = sortBy == null || sortBy.isBlank() ? "createdAt" : sortBy;

        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        return Sort.by(sortDirection, field);
    }

    private void validateQueryParameters(String sortBy, String direction, int page, int size) {
        Map<String, String> validationErrors = new LinkedHashMap<>();
        String field = sortBy == null || sortBy.isBlank() ? "createdAt" : sortBy;

        if (!ALLOWED_SORT_FIELDS.contains(field)) {
            validationErrors.put("sortBy", "Allowed values: " + ALLOWED_SORT_FIELDS);
        }

        if (!"asc".equalsIgnoreCase(direction) && !"desc".equalsIgnoreCase(direction)) {
            validationErrors.put("direction", "Allowed values: asc, desc");
        }

        if (page < 0) {
            validationErrors.put("page", "Page must be greater than or equal to 0");
        }

        if (size < 1 || size > MAX_PAGE_SIZE) {
            validationErrors.put("size", "Size must be between 1 and " + MAX_PAGE_SIZE);
        }

        if (!validationErrors.isEmpty()) {
            throw new InvalidTaskQueryException(validationErrors);
        }
    }
}
