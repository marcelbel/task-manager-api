package taskmanager.exception;

import java.util.Map;

public class InvalidTaskQueryException extends RuntimeException {
    private final Map<String, String> validationErrors;

    public InvalidTaskQueryException(Map<String, String> validationErrors) {
        super("Task query validation failed");
        this.validationErrors = validationErrors;
    }

    public Map<String, String> getValidationErrors() {
        return validationErrors;
    }
}
