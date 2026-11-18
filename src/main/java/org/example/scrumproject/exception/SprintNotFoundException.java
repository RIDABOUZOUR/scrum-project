package org.example.scrumproject.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class SprintNotFoundException extends ResourceNotFoundException {
    public SprintNotFoundException(String message) {
        super(message);
    }
}
