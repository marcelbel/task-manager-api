package taskmanager.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import taskmanager.model.TaskPriority;
import taskmanager.model.TaskStatus;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(TaskNotFoundException.class)
    public ResponseEntity<ApiError> handleTaskNotFound(TaskNotFoundException exception,
                                                       HttpServletRequest request) {
        HttpStatus status = HttpStatus.NOT_FOUND;
        ApiError error = ApiError.of(
                status.value(),
                status.getReasonPhrase(),
                exception.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(status).body(error);
    }

    @ExceptionHandler(InvalidTaskQueryException.class)
    public ResponseEntity<ApiError> handleInvalidTaskQuery(InvalidTaskQueryException exception,
                                                           HttpServletRequest request) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        ApiError error = ApiError.validation(
                status.value(),
                status.getReasonPhrase(),
                exception.getMessage(),
                request.getRequestURI(),
                exception.getValidationErrors()
        );
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException exception,
                                                     HttpServletRequest request) {
        Map<String, String> validationErrors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(fieldError ->
                validationErrors.put(fieldError.getField(), fieldError.getDefaultMessage())
        );

        HttpStatus status = HttpStatus.BAD_REQUEST;
        ApiError error = ApiError.validation(
                status.value(),
                status.getReasonPhrase(),
                "Request validation failed",
                request.getRequestURI(),
                validationErrors
        );
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException exception,
                                                       HttpServletRequest request) {
        Map<String, String> validationErrors = new LinkedHashMap<>();
        validationErrors.put(exception.getName(), buildTypeMismatchMessage(exception));

        HttpStatus status = HttpStatus.BAD_REQUEST;
        ApiError error = ApiError.validation(
                status.value(),
                status.getReasonPhrase(),
                "Request parameter validation failed",
                request.getRequestURI(),
                validationErrors
        );
        return ResponseEntity.badRequest().body(error);
    }

    private String buildTypeMismatchMessage(MethodArgumentTypeMismatchException exception) {
        if (exception.getRequiredType() == TaskStatus.class) {
            String allowedStatuses = Arrays.stream(TaskStatus.values())
                    .map(Enum::name)
                    .collect(Collectors.joining(", "));
            return "Allowed values: " + allowedStatuses;
        }

        if (exception.getRequiredType() == TaskPriority.class) {
            String allowedPriorities = Arrays.stream(TaskPriority.values())
                    .map(Enum::name)
                    .collect(Collectors.joining(", "));
            return "Allowed values: " + allowedPriorities;
        }

        if (exception.getRequiredType() == int.class || exception.getRequiredType() == Integer.class) {
            return "Value must be a number";
        }

        return "Invalid value";
    }
}
