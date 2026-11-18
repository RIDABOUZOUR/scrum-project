package org.example.scrumproject.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class SprintBacklogNotFoundException extends ResourceNotFoundException {
    public SprintBacklogNotFoundException(String message) {
        super(message);
    }
}
